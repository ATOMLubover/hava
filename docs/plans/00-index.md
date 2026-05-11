# Hava 计划索引

这组文档只保留当前版本真正要做的事，不再混入 Spring 术语和无关扩展。

## 固定约束

- 容器统一使用 `component`，不使用 `bean`
- HTTP 接入统一使用 `handler`，不使用 `controller`
- `@Autowired` 只允许标在构造函数上
- 只支持 `singleton` component，包括用户 component 和 infra component
- 不支持懒加载
- 不支持循环注入，当前阶段也不做检测
- 启动主线固定由 `Application.run(...)` 编排
- `ApplicationContext` 只保存最终 component 结果
- 没有明确授权时，不新增另一套同义函数和命名

## 阅读顺序

1. `01-requirements-mapping.md`
2. `02-architecture.md`
3. `03-application-context.md`
4. `04-http-layer.md`
5. `05-phased-implementation.md`
6. `06-aop-implementation.md`
7. `07-demo-and-defense.md`

## 当前主线

- `Application` 只做启动入口
- `Application` 负责扫描、过滤、实例化、注入、代理化和结果组装
- `ApplicationContext` 只做 component 检索
- HTTP 层只做接入，不重复实现底层协议
- 重点是 component 容器主链清楚，而不是功能堆砌
