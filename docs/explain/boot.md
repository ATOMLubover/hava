# Boot 过程说明

这份文档严格对应当前实现，按启动时序列出每一步、涉及接口/类/方法和存在理由。

## Step 0: 启动入口

- 接口/类/方法：`Application.run(String basePackage)`
- 作用：编排全部启动流程，产出最终 `ApplicationContext`

## Step 1: 扫描 class

- 接口/类/方法：`ClassScanner.scan(String basePackage)`
- 输出：`List<ClassDefination>`
- 说明：`ClassDefination` 只是 `Class<?>` 的封装

为什么需要：

- 把“找到 class”与“如何解释 class”分离

## Step 2: 用 `ComponentDefinationCollector` 收集 component 定义

- 接口/类/方法：
  - `ComponentDefinationCollector.collect(...)`
  - `ComponentFilter.match(Class<?> clazz)`
- 实现位置：`ComponentDefinationCollector` 内部 stream
- 输出：`HashMap<Class<?>, ComponentDefination>`

为什么需要：

- component 定义是后续实例化和依赖解析的输入

## Step 3: 用 `AdvisorCollector` 收集 advisor 元数据

- 接口/类/方法：
  - `AdvisorCollector.collect(...)`
  - `AspectFilter.match(Class<?> clazz)`
- 注解：`@Aspect`, `@Around`
- 实现位置：`AdvisorCollector` 内部 stream
- 输出：`HashMap<String, List<Advisor>> advisorsByPointcut`

关键格式：

- key：`全限定名.方法名`

为什么需要：

- advisor 收集必须在启动扫描阶段完成
- `advisorsByPointcut` 只允许局部变量，不做全局状态

## Step 4: 校验 advisor 元数据

- 接口/类/方法：`AdvisorCollector.validateAdvisor(Advisor advisor)`
- 校验内容：
  1. `@Around` pointcut 格式合法
  2. pointcut 必须是全限定名
  3. advisor 方法签名必须是 `(AspectContext)`

为什么需要：

- 提前失败，避免运行期代理调用才暴雷

## Step 5: 进入 component 构建主循环（stream）

- 接口/类/方法：`ComponentAssembler.assemble(...)`
- 输入：
  - `componentDefinations`
  - `advisorsByPointcut`
  - 局部 `aspectCache`
  - `rawComponents`
  - `components`
  - `creating`

为什么需要：

- 统一处理“创建原始对象 + 立即代理化 + 缓存最终对象”

## Step 6: 构造函数实例化原始 component

- 接口/类/方法：`SingletonInstantiator.instantiate(...)`
- 依赖解析回调：`ComponentAssembler.retrieveDependency(...)`

为什么需要：

- 保持构造函数注入模式
- 依赖接口时可拿到代理，依赖实现类时可拿到原始实例

## Step 7: 为当前 component 计算方法增强链

- 接口/类/方法：`AspectMethodChainBuilder.build(...)`
- 输出：`HashMap<Method, List<AspectInteceptor>>`

执行内容：

1. 枚举 component 声明方法
2. 生成 pointcut key：`componentClass.getName() + "." + method.getName()`
3. 在 `advisorsByPointcut` 查命中 advisor 列表
4. 命中则把 `Advisor` 转成 `AspectInteceptor`
5. 写入 `Map<Method, List<AspectInteceptor>>`

重载限制：

- 同名重载命中时直接抛错（第一版不支持）

## Step 8: 懒创建 aspect 实例并转成执行节点

- 接口/类/方法：
  - `AspectInteceptorFactory.create(...)`
  - `AspectInteceptorFactory.createAspectInstance(...)`
  - `AdvisorAspectInteceptor`

策略：

- `aspectCache.computeIfAbsent(aspectClass, ...)`
- 每个 aspect 类只实例化一次
- 只允许无参构造

为什么需要：

- aspect 不属于 component 生命周期
- 仍要避免重复 new aspect 实例

## Step 9: 立即 `tryProxy`

- 接口/类/方法：`ComponentAssembler.tryProxy(...)`
- 规则：
  - 无增强链：返回原始对象
  - 有增强链：创建 `AspectProxy`

为什么需要：

- 你要求 component 在创建后立刻代理化

## Step 10: `AspectProxy` 接管方法调用

- 接口/类/方法：`AspectProxy.invoke(...)`
- 内部状态：`Map<Method, List<AspectInteceptor>> methodAspects`

调用过程：

1. 取当前 `Method` 对应的增强链
2. 创建 `AspectContext`
3. 调用 `context.next()`

## Step 11: `AspectContext` 链式推进

- 接口/类/方法：`AspectContext.next()`

逻辑：

1. 若还有下一个 `AspectInteceptor`，执行 `intercept(context)`
2. 若链结束，反射调用目标方法

为什么需要：

- 支持同一方法命中多个 advisor，并按扫描顺序执行

## Step 12: 产出最终 `ApplicationContext`

- 接口/类/方法：`new ApplicationContext(componentDefinations, components)`
- 说明：`ApplicationContext` 只保存“最终可用 component map”

为什么需要：

- 启动编排放在 `Application`
- `ApplicationContext` 退化为检索容器，职责更干净

## 关键类和接口存在理由

- `ClassDefination`: 满足“class 的统一封装”
- `ClassScanner`: 只做 class 扫描
- `ComponentFilter`: component 定义筛选
- `AspectFilter`: aspect 类筛选
- `ComponentDefinationCollector`: component 定义组装器
- `AdvisorCollector`: advisor 元数据组装器
- `ComponentAssembler`: component 创建与代理化总装器
- `AspectMethodChainBuilder`: method 维度增强链构建器
- `AspectInteceptorFactory`: advisor 到链节点的转换工厂
- `Advisor`: advisor 元数据载体
- `AspectInteceptor`: 增强链节点抽象
- `AdvisorAspectInteceptor`: advisor method 到链节点的适配器
- `AspectContext`: 调用上下文 + 链推进器
- `AspectProxy`: 按方法持有增强链并执行代理调用
- `ApplicationContext`: 最终检索容器
