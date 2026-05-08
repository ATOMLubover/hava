# Demo 设计与答辩准备

## 1. 推荐 Demo 主题

推荐做一个非常小但调用链完整的业务：`User`。

原因：

- 容易理解
- 容易展示 HTTP -> IOC -> AOP -> Event 的全链路
- 不会把精力浪费在业务建模上

推荐场景：

1. 查询用户
2. 创建用户
3. 创建后发布事件写审计日志

## 2. 推荐 Demo 结构

```text
com.lubover.demo
├── DemoApplication
├── config
│   └── ServerConfig
├── controller
│   └── UserController
├── service
│   ├── UserService
│   └── UserServiceImpl
├── event
│   └── UserCreatedEvent
└── listener
    ├── AuditLogListener
    └── WelcomeMessageListener
```

## 3. 推荐 Demo 调用链

### 场景 A：查询用户

```text
HTTP GET /users/name
-> WebServer
-> Router
-> UserController.name()
-> UserService.findName()
-> AOP interceptor before
-> target method
-> AOP interceptor after
-> return response
```

### 场景 B：创建用户

```text
HTTP POST /users/create
-> WebServer
-> FilterChain
-> Router
-> UserController.create()
-> UserService.create()
-> publish UserCreatedEvent
-> AuditLogListener
-> WelcomeMessageListener
-> return response
```

这个链条非常适合答辩，因为一个请求能把多个知识点串起来。

## 4. 答辩时必须能讲清楚的五条主线

### 4.1 IOC 流程

建议固定表述：

```text
Application.run()
-> 创建 ApplicationContext
-> 扫描组件类
-> 注册 BeanDefinition
-> 预实例化 singleton
-> 反射注入依赖
-> 将最终 bean 放入 singleton 池
```

重点回答：

- BeanDefinition 存什么
- singleton 池存什么
- 为什么要有“正在创建集合”

### 4.2 AOP 流程

建议固定表述：

```text
容器创建 bean
-> 判断 bean 是否匹配切面
-> 若匹配则创建 JDK 动态代理
-> 外部调用代理对象方法
-> 进入 MethodInterceptor 链
-> invocation.proceed()
-> 调用目标方法
```

重点回答：

- 为什么第一版只支持接口代理
- 为什么代理对象要放进 singleton 池

### 4.3 HTTP 路由流程

建议固定表述：

```text
JDK HttpServer 收到请求
-> 生成 HttpExchange
-> 适配为 HavaRequest/HavaResponse
-> Router 查找 RouteDefinition
-> 反射调用 Controller 方法
-> 写回 HTTP 响应
```

重点回答：

- 为什么不手写 TCP/HTTP 解析
- 为什么要做 Request/Response 适配层

### 4.4 事件机制流程

建议固定表述：

```text
业务方法发布事件
-> EventPublisher 找到匹配监听器
-> 按事件类型分发
-> 多个监听器独立执行
```

重点回答：

- 为什么事件机制体现了解耦
- 泛型在监听器匹配中如何发挥作用

### 4.5 FilterChain / Pipeline

建议固定表述：

```text
多个 Filter 通过函数式接口组合成一条链
-> 上一个 Filter 处理后的上下文继续传给下一个
-> 整个过程体现可组合、可扩展能力
```

重点回答：

- 为什么它比 if/else 叠加更可扩展
- 为什么说它体现了函数式编程思想

## 5. 建议在答辩 PPT 中放的类图

```mermaid
classDiagram
    class Application
    class ApplicationContext
    class BeanDefinition
    class WebServer
    class Router
    class UserController
    class UserService
    class ProxyFactory
    class ApplicationEventPublisher

    Application --> ApplicationContext
    ApplicationContext --> BeanDefinition
    ApplicationContext --> ProxyFactory
    ApplicationContext --> ApplicationEventPublisher
    ApplicationContext --> WebServer
    WebServer --> Router
    Router --> UserController
    UserController --> UserService
```

这张图足够说明“应用是如何被容器串起来的”。

## 6. 建议在答辩 PPT 中放的时序图

```mermaid
sequenceDiagram
    participant Client
    participant Web as WebServer
    participant Router
    participant Controller as UserController
    participant Proxy as UserServiceProxy
    participant Target as UserServiceImpl
    participant Event as EventPublisher
    participant Listener as AuditLogListener

    Client->>Web: POST /users/create
    Web->>Router: dispatch(request)
    Router->>Controller: invoke create()
    Controller->>Proxy: createUser()
    Proxy->>Target: invocation.proceed()
    Target->>Event: publish(UserCreatedEvent)
    Event->>Listener: onEvent(event)
    Listener-->>Event: done
    Target-->>Proxy: result
    Proxy-->>Controller: result
    Controller-->>Web: response body
    Web-->>Client: HTTP Response
```

## 7. 设计权衡怎么讲

老师一般会问你“为什么这么设计”。建议提前准备下面这些回答。

### 7.1 为什么只支持 singleton

回答：

> 因为 singleton 已经足以体现 IOC 容器的核心价值：生命周期托管、依赖注入和统一管理。课程项目中优先把主链做完整，比过早扩展 prototype/scope 更重要。

### 7.2 为什么只做字段注入

回答：

> 题目明确要求支持字段注入，所以第一版优先保证字段注入正确可解释。构造器注入可以作为后续扩展，但不影响本次作业核心目标。

### 7.3 为什么不支持循环依赖

回答：

> 循环依赖会引入 early exposure、三级缓存等更复杂机制，不适合作为第一版课程框架的重点。因此当前版本选择显式检测并报错，以保证容器行为可控且易于解释。

### 7.4 为什么选 JDK HttpServer

回答：

> 因为课程重点不在底层协议解析，而在注解、反射、容器、AOP 和事件机制。JDK HttpServer 足够轻量，也能帮助我把更多时间投入到框架核心机制实现上。

### 7.5 为什么 AOP 只支持接口代理

回答：

> 题目要求体现动态代理，JDK 动态代理已经可以直接满足，而且实现路径清晰、便于解释。若扩展到类代理，需要额外引入字节码增强技术，会显著增加复杂度。

## 8. 最后交付前的检查清单

在提交前至少确认下面内容都准备好：

1. `ApplicationContext` 启动日志清晰
2. 至少 1 个 `@Controller`
3. 至少 1 个 `@Service` 注入到 Controller
4. 至少 1 个 `@ConfigurationProperties` 生效
5. 至少 1 个 AOP 代理成功拦截
6. 至少 1 个事件发布给多个监听器
7. 至少 1 条 FilterChain/Pipeline 演示链
8. HTTP 请求可以真实跑通
9. 架构图和时序图已整理到说明书

这 9 项都满足后，你的项目就已经不再是低复杂度实现了。
