# Hava 项目计划索引

这组文档的目标不是再讲一遍概念，而是把 `hava` 这个课程项目拆成可以逐步实现的工程计划。

建议阅读顺序：

1. `01-requirements-mapping.md`
2. `02-architecture.md`
3. `03-application-context.md`
4. `04-http-layer.md`
5. `05-phased-implementation.md`
6. `06-demo-and-defense.md`

当前建议的项目定位：

- 项目类型：注解驱动轻量级 HTTP 应用框架
- 业务接入层选择：方案 B，路由机制
- 核心主线：`Application` 启动 `ApplicationContext`，由容器统一完成扫描、注册、实例化、注入、代理、事件注册、Web 启动
- HTTP 接入方式：直接基于 JDK 自带 `com.sun.net.httpserver.HttpServer`

这样设计可以满足作业要求，因为：

- IOC、DI、配置绑定、事件机制、AOP、函数式扩展都能放进统一容器生命周期
- HTTP 路由层可以作为“业务接入层”覆盖作业中的方案 B
- 不需要手写 TCP/HTTP 解析，重点可以放在框架机制本身，而不是底层协议细节

建议的实现顺序：

1. 先完成 `Application` / `ApplicationContext` / 单例 IOC / 字段注入
2. 再补配置绑定
3. 再补 AOP 动态代理和拦截器链
4. 再补事件总线
5. 再补函数式 FilterChain / Pipeline
6. 最后接入 HTTP 路由和 Demo

注意：

- 第一阶段只实现 singleton bean
- 暂不处理循环依赖，但要显式检测并报错
- AOP 第一版建议只支持“接口代理”，避免过早引入 CGLIB 类字节码复杂度
- 整个框架的解释重点，不是“功能数量”，而是“调用链是否清楚、模块是否解耦”
