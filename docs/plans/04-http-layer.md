# HTTP 接入层设计

## 1. 核心结论

你不需要手动解析 TCP 流。

推荐直接使用 JDK 自带：

```java
com.sun.net.httpserver.HttpServer
```

它会帮你处理：

- 端口监听
- HTTP 请求解析
- Header 读取
- Body 输入流
- Response 输出流

你要做的是“框架适配”而不是“协议实现”。

## 2. 为什么这非常适合课程项目

用 JDK `HttpServer` 有几个直接好处：

1. 无需引入 Tomcat/Jetty，框架更轻
2. 代码量小，适合课程作业
3. 你可以把精力放在容器、AOP、事件、配置绑定上
4. 很容易向老师解释“HTTP 只是入口适配层”

## 3. 推荐的 Web 模块结构

```text
com.lubover.web
├── annotation
│   ├── RequestMapping.java
│   ├── GetMapping.java
│   ├── PostMapping.java
│   ├── RequestParam.java
│   └── RequestBody.java
├── server
│   └── WebServer.java
├── route
│   ├── Router.java
│   └── RouteDefinition.java
├── handler
│   ├── HandlerMethod.java
│   ├── HandlerMethodInvoker.java
│   └── HandlerArgumentResolver.java
└── adapter
    ├── HavaRequest.java
    ├── HavaResponse.java
    └── HttpExchangeAdapter.java
```

## 4. Web 层职责拆分

### 4.1 `WebServer`

职责：

- 创建 JDK `HttpServer`
- 监听端口
- 接收 `HttpExchange`
- 调用 `Router.dispatch()`

建议骨架：

```java
public class WebServer {

    private final Router router;
    private final ServerConfig serverConfig;

    public void start() {
        HttpServer server = HttpServer.create(new InetSocketAddress(serverConfig.getPort()), 0);
        server.createContext("/", exchange -> {
            HavaRequest request = HttpExchangeAdapter.adaptRequest(exchange);
            HavaResponse response = HttpExchangeAdapter.adaptResponse(exchange);
            router.dispatch(request, response);
        });
        server.start();
    }
}
```

### 4.2 `Router`

职责：

- 保存路径和处理器映射关系
- 根据请求方法 + 路径查找 handler
- 找到后调用 `HandlerMethodInvoker`

典型映射键：

```text
GET /users/detail
POST /users
```

### 4.3 `RouteDefinition`

职责：

- 表示一条静态路由定义

建议字段：

```java
public class RouteDefinition {
    private String httpMethod;
    private String path;
    private Object controller;
    private Method handlerMethod;
}
```

### 4.4 `HandlerMethodInvoker`

职责：

- 解析方法参数
- 反射调用 Controller 方法
- 处理返回值

这一步会大量使用反射，是答辩时可以重点讲的部分。

## 5. Request/Response 从哪里来

JDK `HttpServer` 提供的是 `HttpExchange`。

你可以把它包成自己的接口，避免业务代码直接依赖 JDK API。

### 5.1 `HavaRequest`

建议包含：

- `String method`
- `String path`
- `Map<String, List<String>> headers`
- `Map<String, String> queryParams`
- `String body`

### 5.2 `HavaResponse`

建议包含：

- `int status`
- `Map<String, List<String>> headers`
- `write(String body)`
- `json(String body)`

### 5.3 `HttpExchangeAdapter`

职责：

- 从 `HttpExchange` 读取请求信息
- 构造 `HavaRequest`
- 负责将 `HavaResponse` 最终写回 `HttpExchange`

这样业务 Controller 不会直接碰到底层输入输出流。

## 6. Controller 路由如何注册

容器刷新完成后，`ApplicationContext.registerRoutes()` 应执行：

1. 找出所有 `@Controller` bean
2. 读取类级别 `@RequestMapping`
3. 读取方法级别 `@GetMapping` / `@PostMapping`
4. 拼出完整路径
5. 注册到 `Router`

示例：

```java
@Controller
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/detail")
    public String detail() {
        return userService.findById(1L);
    }
}
```

最终注册路由：

```text
GET /users/detail -> UserController.detail()
```

## 7. HTTP 请求的完整数据流

```mermaid
sequenceDiagram
    participant Client
    participant HttpServer
    participant Adapter as HttpExchangeAdapter
    participant Router
    participant Invoker as HandlerMethodInvoker
    participant Controller
    participant Service

    Client->>HttpServer: HTTP Request
    HttpServer->>Adapter: HttpExchange
    Adapter->>Router: HavaRequest / HavaResponse
    Router->>Invoker: matched RouteDefinition
    Invoker->>Controller: invoke handler method
    Controller->>Service: business call
    Service-->>Controller: result
    Controller-->>Invoker: return value
    Invoker-->>Adapter: response body
    Adapter-->>Client: HTTP Response
```

## 8. 如果你想体现函数式扩展机制，HTTP 是非常好的挂载点

可以在 Web 层前面加一个请求过滤链：

```java
FilterChain<WebContext> chain = FilterChain.of(
    ctx -> logFilter.apply(ctx),
    ctx -> authFilter.apply(ctx),
    ctx -> traceFilter.apply(ctx)
);
```

请求流可以变成：

```text
HttpServer -> FilterChain -> Router -> Controller
```

这样你就把“函数式扩展能力”直接展示在 HTTP 请求主链上了。

## 9. 第一版 HTTP 层建议只做这些能力

先不要做太多动态路由和复杂参数绑定。

第一版足够的能力是：

1. 支持 `GET` / `POST`
2. 支持静态路径匹配
3. Controller 返回 `String`
4. 查询参数解析
5. 基础异常响应

如果还有时间，再补：

1. JSON 请求体绑定
2. 路径变量
3. 全局异常处理
4. 返回对象自动序列化

## 10. 推荐答辩讲法

关于“HTTP request 和 response 从哪里来”，你可以直接这样说：

> Hava 没有重复实现底层 HTTP 协议，而是基于 JDK 提供的轻量 `HttpServer` 作为网络接入层。JDK 已经把请求解析为 `HttpExchange`，框架只需要把它适配为自己的 `HavaRequest` 和 `HavaResponse`，再交给 Router 分发到容器管理的 Controller 方法。这使得项目重心集中在 IOC、AOP、事件和扩展机制上。

这段话会很稳，因为它体现了明确的工程取舍。
