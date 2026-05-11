# HTTP 接入层设计

## 核心结论

HTTP 层继续直接使用 JDK `HttpServer`。这里做的是接入适配，不是协议重写。

## 术语约束

- 路由目标统一叫 `handler`
- 不再写 `controller`
- handler 也是容器管理的 component

## 最小 Web 结构

```text
web
├── server
├── route
├── handler
└── adapter
```

## 责任划分

### `WebServer`

- 启动 `HttpServer`
- 接收 `HttpExchange`
- 交给 `Router`

### `Router`

- 保存 `HTTP method + path -> handler method` 的映射
- 按请求分发到目标 handler

### `HandlerMethodInvoker`

- 解析参数
- 反射调用 handler 方法
- 处理返回值

## 路由注册规则

1. 容器启动后扫描 `@Handler` component
2. 读取类级和方法级路由注解
3. 生成路由定义
4. 注册进 `Router`

## 依赖注入规则

handler 内部依赖同样只允许构造函数注入，例如：

```java
@Handler
public class UserHandler {

    private final UserService userService;

    @Autowired
    public UserHandler(UserService userService) {
        this.userService = userService;
    }
}
```

## 第一版 HTTP 能力

- 支持 `GET` / `POST`
- 支持静态路径
- handler 返回 `String`
- 基础 query 参数解析
- 基础异常响应

其余能力等容器主链稳定后再补。

## 请求主链

```text
HttpServer -> Router -> HandlerMethodInvoker -> Handler
```
