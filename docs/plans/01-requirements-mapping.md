# 作业要求映射

## 定位

Hava 不是“只有 HTTP 的小工具”，而是一个以 `ApplicationContext` 为核心的轻量级应用框架。HTTP 只是接入层，核心是 component 容器。

## 对应关系

| 作业要求 | Hava 对应模块 | 当前约束 |
|---|---|---|
| 自动化 | `Application` + `ApplicationContext` | 启动时完成扫描、注册、实例化、注入、路由注册 |
| IOC / DI | `ApplicationContext` + `ComponentDefination` | 只管理 singleton component，`@Autowired` 仅构造函数注入 |
| 反射 | 扫描、构造函数调用、handler 方法调用 | 不做字段注入 |
| 注解 | `@Component`、`@Service`、`@Handler`、`@Autowired` | 术语统一，不引入 `@Controller` |
| 动态代理 / AOP | `tryProxy(...)` 预留点 | 先依附现有创建链，不单独造第二套生命周期 |
| 业务接入层 | `HttpServer` + `Router` + `HandlerMethod` | 请求最终分发到 handler |
| 可扩展 | 代理、事件、过滤链 | 都挂在容器主链上，不单独启动 |

## 明确不做的事

- 不使用 `bean`、`controller` 这类外部术语
- 不支持字段注入
- 不支持多作用域
- 不支持懒加载
- 不支持循环注入，当前阶段也不检测

## 答辩表述

> Hava 是一个注解驱动的轻量级 Java HTTP 应用框架。它以 `ApplicationContext` 为核心，统一管理 component 的扫描、注册、单例实例化和构造函数注入，再把 HTTP 请求分发到容器管理的 handler。
