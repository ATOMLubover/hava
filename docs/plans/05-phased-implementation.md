# 分阶段实现路线

这份文档按“真正可以动手编码”的顺序拆解项目。每个阶段都包含：

- 目标
- 要新增的类
- 关键实现点
- 验收标准

建议严格按顺序推进，不要并行展开太多模块。

## Phase 0: 清理骨架与命名

### 目标

把当前仓库从“实验骨架”整理成可持续演进的框架项目。

### 要做的事

1. 保留 `Application`
2. 重写 `ApplicationContext`
3. 将 `ComponentDefination` 更名为 `BeanDefinition`
4. 创建基础包结构

### 建议新增类

```text
com.lubover.core.annotation.HavaApplication
com.lubover.core.annotation.Component
com.lubover.core.annotation.Service
com.lubover.core.annotation.Controller
com.lubover.core.annotation.Autowired
com.lubover.core.bean.BeanDefinition
com.lubover.core.exception.BeanCreationException
com.lubover.core.exception.NoSuchBeanException
```

### 验收标准

- 项目目录清晰
- 所有核心名词稳定下来
- 不再继续沿用 `ComponentDefination` 这样的临时命名

## Phase 1: 注解与 BeanDefinition 元数据

### 目标

先把容器要识别的元信息定义好。

### 要做的事

1. 实现组件注解
2. 实现配置绑定注解
3. 定义 `BeanDefinition`

### 建议新增类

```text
com.lubover.core.annotation.ConfigurationProperties
com.lubover.core.bean.BeanDefinition
```

### `BeanDefinition` 第一版字段

```java
private final String beanName;
private final Class<?> beanClass;
private final boolean singleton;
private final String configurationPrefix;
private final boolean controller;
private final boolean service;
```

### 验收标准

- 给一个 class 打上 `@Service` 后，容器可以识别它是候选 bean
- `BeanDefinition` 能完整描述一个 bean 的创建信息

## Phase 2: 类扫描与 BeanDefinition 注册

### 目标

实现“扫描 -> 注册”。

### 要做的事

1. 从 base package 扫描 `.class`
2. 加载 `Class<?>`
3. 筛选组件类
4. 转成 `BeanDefinition`
5. 放入 `beanDefinitions`

### 建议新增类

```text
com.lubover.core.scan.ClassPathScanner
com.lubover.core.scan.ComponentCandidateResolver
com.lubover.core.bean.BeanNameGenerator
```

### 技术建议

- 使用 `ClassLoader.getResources(path)` 找包路径
- 先只考虑文件系统 classpath，不着急支持 jar 扫描
- beanName 默认使用类名首字母小写，如 `UserService -> userService`

### 验收标准

- 启动时可以打印扫描到的组件列表
- `ApplicationContext` 中能拿到所有 `BeanDefinition`

## Phase 3: singleton 容器与字段注入

### 目标

完成最关键的 IOC/DI 主链。

### 要做的事

1. 实现 `refresh()` 主流程
2. 实现 `preInstantiateSingletons()`
3. 实现 `getBean(String)`
4. 实现 `getBean(Class<?>)`
5. 实现 `@Autowired` 字段注入
6. 实现循环依赖检测

### 建议新增类

```text
com.lubover.core.inject.DependencyInjector
com.lubover.core.inject.DependencyResolver
```

### 关键实现顺序

1. 先让 `getBean(beanName)` 能通过无参构造创建对象
2. 再给 `createBean()` 加字段注入
3. 再做按类型查找
4. 最后加循环依赖检测

### 最小验证用例

```java
@Service
class UserService {}

@Controller
class UserController {
    @Autowired
    private UserService userService;
}
```

验收点：

- `context.getBean(UserController.class)` 成功
- `userController.userService` 不为 `null`

## Phase 4: 配置加载与配置绑定

### 目标

实现 `application.properties` / `application.yaml` 到对象的绑定。

### 要做的事

1. 定义 `Environment`
2. 实现 `PropertiesLoader`
3. 可选实现 `YamlLoader`
4. 实现 `ConfigurationBinder`
5. 在 bean 创建阶段做绑定

### 建议新增类

```text
com.lubover.core.config.Environment
com.lubover.core.config.PropertiesLoader
com.lubover.core.config.YamlLoader
com.lubover.core.config.ConfigurationBinder
```

### 最小验证用例

```java
@ConfigurationProperties(prefix = "server")
public class ServerConfig {
    private int port;
}
```

配置文件：

```properties
server.port=8080
```

验收点：

- `ServerConfig.port == 8080`

## Phase 5: AOP 动态代理与拦截器链

### 目标

满足作业里 AOP + 动态代理的要求。

### 要做的事

1. 定义切面注解，如 `@LogExecution`
2. 定义 `MethodInterceptor`
3. 定义 `MethodInvocation`
4. 实现 `ProxyFactory`
5. 在 bean 创建后执行代理包装

### 建议新增类

```text
com.lubover.aop.annotation.LogExecution
com.lubover.aop.interceptor.MethodInterceptor
com.lubover.aop.interceptor.MethodInvocation
com.lubover.aop.proxy.ProxyFactory
```

### 关键取舍

- 第一版只代理实现了接口的 bean
- 使用 JDK `Proxy.newProxyInstance(...)`
- 拦截器链通过 `invocation.proceed()` 向后传递

### 最小验证用例

```java
public interface UserService {
    String findName(Long id);
}

@Service
@LogExecution
public class UserServiceImpl implements UserService {
    public String findName(Long id) {
        return "hava";
    }
}
```

验收点：

- 调用 `findName()` 时能看到 before/after 增强
- 最终业务逻辑仍然正确执行

## Phase 6: 事件机制

### 目标

实现泛型化的事件发布与监听。

### 要做的事

1. 定义 `ApplicationEvent`
2. 定义 `ApplicationListener<T>`
3. 定义 `ApplicationEventPublisher`
4. 容器启动后自动注册监听器
5. 支持业务代码发布事件

### 建议新增类

```text
com.lubover.event.ApplicationEvent
com.lubover.event.ApplicationListener
com.lubover.event.ApplicationEventPublisher
com.lubover.event.SimpleEventPublisher
```

### 泛型体现点

```java
public interface ApplicationListener<T extends ApplicationEvent> {
    void onEvent(T event);
}
```

### 最小验证用例

- `UserCreatedEvent`
- `AuditLogListener`

验收点：

- Controller 或 Service 发布事件后，多个监听器都能收到

## Phase 7: 函数式 FilterChain / Pipeline

### 目标

明确体现“函数式组合能力”。

### 要做的事

1. 定义 `Filter<T>`
2. 定义 `FilterChain<T>`
3. 定义 `PipelineContext`
4. 提供链式执行能力

### 建议新增类

```text
com.lubover.pipeline.Filter
com.lubover.pipeline.FilterChain
com.lubover.pipeline.PipelineContext
```

### 设计建议

- 直接基于 Java 函数式接口
- 支持 `andThen` 或 `of(list)` 组合

示例：

```java
FilterChain<PipelineContext> chain = FilterChain.of(
    ctx -> ctx.put("traceId", "abc"),
    ctx -> ctx.put("startTime", System.currentTimeMillis())
);
```

### 验收标准

- 能清楚展示多个过滤器顺序执行
- 上下文在链中被逐步增强

## Phase 8: HTTP 路由机制

### 目标

实现作业的业务接入层方案 B。

### 要做的事

1. 接入 JDK `HttpServer`
2. 封装 `HavaRequest` / `HavaResponse`
3. 实现 `Router`
4. 实现 `@RequestMapping` / `@GetMapping` / `@PostMapping`
5. 扫描 Controller 方法并注册路由
6. 请求到达时反射调用 Controller 方法

### 建议新增类

```text
com.lubover.web.server.WebServer
com.lubover.web.route.Router
com.lubover.web.route.RouteDefinition
com.lubover.web.handler.HandlerMethodInvoker
com.lubover.web.adapter.HavaRequest
com.lubover.web.adapter.HavaResponse
com.lubover.web.adapter.HttpExchangeAdapter
```

### 最小验证用例

```java
@Controller
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/name")
    public String name() {
        return userService.findName(1L);
    }
}
```

验收点：

- 访问 `/users/name` 能得到响应
- Controller 是从容器里取得，不是手动 new

## Phase 9: Demo、测试与答辩文档

### 目标

把框架机制串成一个完整故事。

### Demo 场景建议

做一个用户查询或用户创建流程：

1. HTTP 请求进来
2. 经过 FilterChain
3. Router 调到 `UserController`
4. Controller 调 `UserService`
5. `UserService` 被 AOP 代理记录日志
6. `UserService` 发布 `UserCreatedEvent`
7. `AuditListener` 和 `MessageListener` 收到事件
8. 返回 HTTP 响应

### 必须准备的文档

1. 架构图
2. IOC 启动链
3. AOP 调用链
4. HTTP 请求链
5. 设计取舍说明

### 验收标准

- 演示时每一个模块都能对应到作业要求
- 不是“多个零散功能”，而是一条完整调用链

## 推荐开发节奏

严格建议按下面节奏推进：

1. 先完成 Phase 0 到 Phase 3
2. 让 IOC/DI 独立可跑
3. 再做 Phase 4 和 Phase 5
4. 再做 Phase 6 和 Phase 7
5. 最后做 Phase 8 和 Phase 9

原因：

- Web 层必须建立在容器可用的前提上
- AOP、事件也依赖容器完成 bean 生命周期管理
- 只要 `ApplicationContext` 核心没稳，后面所有模块都会反复返工

## 每阶段完成后建议立刻验证的命令

当前项目是 Maven 工程，建议每个阶段后至少运行：

```bash
mvn test
mvn -q -DskipTests package
```

如果暂时没写测试，也至少确保：

- 编译通过
- Demo 主流程可运行
- 日志能清楚打印启动过程
