# 作业要求映射

## 1. HTTP 框架是否可以满足题目要求

可以。

前提是你做的不是“只会收发请求的迷你 WebServer”，而是一个以 HTTP 为入口、但内部具备 IOC、DI、AOP、配置绑定、事件机制、函数式扩展点的注解驱动轻量级应用框架。

换句话说：

- HTTP 只是业务接入层
- `ApplicationContext` 才是框架核心
- 作业真正看重的是容器机制、解耦方式、扩展机制、调用链解释能力

## 2. 各要求点和 HTTP 框架的对应关系

| 作业要求 | 在 Hava 中的对应模块 | 说明 |
|---|---|---|
| 自动化 | `Application` + `ApplicationContext` | 启动后自动扫描、注册、实例化、注入、路由注册、事件注册 |
| 解耦 | `BeanDefinition`、AOP、事件总线、Router | Controller 不手动 new Service，Service 不手动调审计逻辑 |
| 可扩展 | `FilterChain`、事件监听器、拦截器链 | 新增过滤器、监听器、切面时不改主流程 |
| 可解释 | 启动链、创建链、调用链文档 | 可以清晰讲清楚容器与请求处理全过程 |
| 泛型 | `ApplicationEvent<T>`、`EventListener<T>`、`FilterChain<T>` | 事件和管道最适合体现泛型 |
| 反射 | 扫描、实例化、字段注入、配置绑定、控制器方法调用 | 容器核心能力 |
| 注解 | `@Component`、`@Autowired`、`@Controller`、`@GetMapping`、`@EventListener` | 元信息声明 |
| 动态代理 | AOP 代理 | 使用 JDK `Proxy` 包装接口 bean |
| AOP | `MethodInterceptor` 链 | 方法调用前后增强 |
| 函数式 | `FilterChain` / `Pipeline` | 用函数组合体现扩展点 |
| 业务接入层 | 路由机制 | 对应题目方案 B |

## 3. HTTP 框架中每一层对应什么要求点

### 3.1 启动层

- 类：`Application`
- 责任：读取启动类、创建 `ApplicationContext`、触发 `refresh()`、最后启动 WebServer
- 对应要求：IOC 流程可解释性、自动化

### 3.2 容器层

- 类：`ApplicationContext`
- 责任：扫描、注册、实例化、注入、代理包装、监听器注册
- 对应要求：IOC、DI、反射、注解

### 3.3 AOP 层

- 类：`ProxyFactory`、`MethodInterceptor`、`MethodInvocation`
- 责任：为符合条件的 bean 生成代理对象，执行拦截器链
- 对应要求：动态代理、AOP

### 3.4 配置层

- 类：`Environment`、`PropertiesLoader`、`ConfigurationBinder`
- 责任：读取 `application.properties` 或 `application.yaml` 并绑定到对象
- 对应要求：反射、配置绑定

### 3.5 事件层

- 类：`ApplicationEventPublisher`、`ApplicationListener<T>`
- 责任：发布事件、注册监听器、广播通知
- 对应要求：泛型、注解、扩展能力

### 3.6 HTTP 路由层

- 类：`WebServer`、`Router`、`HandlerMethod`
- 责任：把 URL 映射到 Controller 方法
- 对应要求：业务接入层方案 B

### 3.7 函数式扩展层

- 类：`FilterChain<T>`、`PipelineContext`
- 责任：对请求前处理、后处理、上下文加工、扩展逻辑进行链式组合
- 对应要求：函数式、可扩展

## 4. 你是否需要手动解析 TCP 流

不需要。

这是这个项目里最应该避免自己做的部分。原因有两个：

1. 课程重点不在 HTTP 协议解析，而在 Java 框架机制
2. 手写 TCP 解析会消耗大量时间，而且很难在答辩里比容器/AOP/事件更加分

推荐直接使用 JDK 自带的轻量 HTTP 服务器：

- 包：`com.sun.net.httpserver`
- 核心类：`HttpServer`
- 请求/响应载体：`HttpExchange`

`HttpExchange` 已经给你提供了：

- 请求方法：`getRequestMethod()`
- 请求 URI：`getRequestURI()`
- 请求头：`getRequestHeaders()`
- 请求体：`getRequestBody()`
- 响应头：`getResponseHeaders()`
- 响应体输出流：`getResponseBody()`
- 响应状态码发送：`sendResponseHeaders(status, length)`

所以你的工作不是“解析 HTTP”，而是：

1. 把 `HttpExchange` 适配成你自己的 `HavaRequest` 和 `HavaResponse`
2. 把请求交给 `Router`
3. 让 `Router` 找到对应的 Controller 方法
4. 通过容器拿到 Controller bean 并调用它

## 5. 推荐的项目定位表述

答辩时可以这样定义你的项目：

> Hava 是一个注解驱动的轻量级 Java HTTP 应用框架。它以 `ApplicationContext` 为核心，统一管理 Bean 生命周期、依赖注入、AOP、配置绑定、事件机制，并通过内置 Router 将 HTTP 请求分发到业务 Controller。

这个表述同时覆盖：

- 框架不是单纯 WebServer
- HTTP 是接入层而不是全部
- 核心价值在容器驱动的应用运行机制

## 6. 为了更符合课程要求，建议保留的重点

如果时间有限，优先级应当是：

1. `ApplicationContext` 全流程
2. 字段注入
3. AOP 动态代理 + 拦截器链
4. 配置绑定
5. 事件机制
6. HTTP 路由
7. FilterChain / Pipeline

原因：

- 老师通常最关心 IOC、DI、AOP 是否真做出来了
- HTTP 路由只是入口，不是评分核心
- 事件和函数式扩展能明显体现“不是低复杂度实现”
