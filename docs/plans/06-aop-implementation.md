# AOP 完整实现方案

## 最终接口

```java
@Aspect
public class LogAspect {

    @Around("com.demo.UserServiceImpl.findName")
    public Object log(AspectContext context) {
        System.out.println("before");
        Object result = context.next();
        System.out.println("after");
        return result;
    }
}
```

固定规则：

- 类级注解：`@Aspect`
- 方法注解：`@Around("全限定名.方法名")`
- advisor 粒度：method 级
- 不支持重载方法增强

## 启动阶段数据结构

`Application.run(...)` 内部局部变量：

```java
List<ClassDefination> classDefinations;
HashMap<Class<?>, ComponentDefination> componentDefinations;
HashMap<String, List<Advisor>> advisorsByPointcut;
HashMap<Class<?>, Object> aspectCache;
HashMap<Class<?>, Object> components;
```

注意：

- `advisorsByPointcut` 是局部变量，不是全局状态
- aspect 不进 component singleton 容器

## 流程

1. `ClassScanner.scan(basePackage)` -> `List<ClassDefination>`
2. `ComponentDefinationCollector.collect(...)`（内部 `ComponentFilter + stream`）-> `componentDefinations`
3. `AdvisorCollector.collect(...)`（内部 `AspectFilter + stream`）-> `advisorsByPointcut`
4. `ComponentAssembler.assemble(...)`（内部 stream）
5. 每个 component 创建原始实例后立刻 `tryProxy`
6. 命中 advisor 时创建 `AspectProxy`，否则保留原始实例
7. 最终得到“完整代理化后的 component map”
8. 用最终 map 构造 `ApplicationContext`

## Advisor 模型

`Advisor` 只保存元数据：

```java
Class<?> aspectClass;
Method aspectMethod;
String pointcut;
```

不是执行链节点。

## Aspect 实例策略

- 懒创建
- 放在局部 `aspectCache`
- 每个 aspect 实现类只创建一次
- 只允许无参构造

## 代理与调用链

`AspectProxy` 内部保存：

```java
Map<Method, List<AspectInteceptor>> methodAspects;
```

每次被增强方法调用：

1. 创建 `AspectContext`
2. `AspectContext.next()` 按顺序推进 `List<AspectInteceptor>`
3. 链结束后调用目标方法

## 第一版范围

支持：

- method 级 advisor
- 多 advisor 链式执行
- 按扫描顺序执行

不支持：

- 重载方法增强
- 类级增强
- aspect 构造注入
