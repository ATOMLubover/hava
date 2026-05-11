# Demo 与答辩

## 推荐 Demo

继续用 `User` 场景，但只演示最核心的一条链：

```text
HTTP Request
-> WebServer
-> Router
-> UserHandler
-> UserService
-> HTTP Response
```

## 推荐 Demo 结构

```text
demo
├── DemoApplication
├── handler
│   └── UserHandler
└── service
    └── UserService
```

## 答辩时重点讲的四件事

1. `ApplicationContext` 如何扫描并注册 component
2. 为什么所有 component 都是 singleton
3. 为什么 `@Autowired` 只允许构造函数注入
4. HTTP 为什么最终分发到 handler，而不是手动 new 对象

## 固定表述

### 容器主链

```text
scanClasses
-> registerDeinations
-> instantiateComponents
-> createSingleton
-> retrieveComponent
```

### HTTP 主链

```text
HttpServer
-> Router
-> HandlerMethodInvoker
-> Handler
```

## 设计取舍

- 只支持 singleton，因为先把主链做稳
- 只支持构造函数注入，因为依赖关系最清楚
- 不支持懒加载，因为所有 component 都在启动期完成
- 不支持循环注入，也暂时不检测，因为当前版本不打算为此引入额外机制
- 继续使用 JDK `HttpServer`，因为重点不是重复实现协议层

## 交付前检查

1. 至少 1 个 `@Handler`
2. 至少 1 个通过构造函数注入的 `@Service`
3. 容器启动后 singleton component 全部完成实例化
4. 一个 HTTP 请求能真实打到 handler
