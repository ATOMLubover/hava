# 总体架构与模块划分

## 固定术语

| 禁止使用 | 统一使用 |
|---|---|
| bean | component |
| controller | handler |
| getBean | `retrieveComponent` |
| BeanDefinition | `ComponentDefination` |

当前计划直接沿用现有命名，不在本轮计划里再造一套新名词。

## 模块原则

- `Application` 只负责启动
- `ApplicationContext` 是唯一容器核心
- HTTP 层只是接入层
- AOP、事件、过滤链都挂在容器主链上
- 所有 component 一律 singleton

## 当前包结构

```text
com.lubover
├── core
│   ├── annotation
│   ├── scanner
│   ├── application
│   ├── aop
│   ├── instantiator
│   └── component
└── web
```

后续扩展可以加 `aop`、`event`、`pipeline`，但前提是先把 `core` 主链做实。

## 核心对象

- `Application`
- `ApplicationContext`
- `ComponentDefination`
- `ComponentType`
- `@Component`
- `@Service`
- `@Handler`
- `@Autowired`

## 现有函数复用规则

### `Scanner`

- `Scanner` 必须是接口
- `ApplicationContext` 负责注册 scanner
- 默认至少注册两个 scanner：`ComponentScanner`、`AdvisorScanner`
- scanner 的职责是“扫描并收集内容”，不是做实例化

### `ComponentScanner`

- 负责把 component 类转成 `ComponentDefination`
- 注册到 `definations`

### `AdvisorScanner`

- 负责在扫描阶段收集所有 aspect
- 负责把切面类和切面方法解析成 advisor 元数据
- 不在扫描阶段直接创建代理

### `scanClasses(String basePackage)`

- 只负责把 base package 下的 class 全部找出来
- 不负责业务语义判断
- 后续由注册到 `ApplicationContext` 的 scanner 分别处理

### `registerDeinations(List<Class<?>> componentClasses)`

- 为每个候选类创建 `ComponentDefination`
- 注册到 `definations`
- 不在这里实例化

### `instantiateComponents()`

- 启动阶段一次性完成所有 singleton component 的创建
- 先 infra component，再用户 component
- 不允许把未创建实例拖到运行期

### `retrieveComponent(Class<?> clazz)`

- 优先从 `singletons` 读取
- 在启动期可用于递归补齐依赖
- 启动完成后只应返回已存在实例

### `createInfra(ComponentDefination defination)`

- 创建框架自己的 infra component
- 也必须进入 `singletons`

### `createSingleton(ComponentDefination defination)`

- 创建用户 component
- 只允许构造函数注入
- 创建完成后写入 `singletons`

### `tryProxy(ComponentDefination defination)`

- 作为 AOP 挂点保留
- 不要独立出第二套实例化流程
- 只负责决定是否代理和调用代理创建器
- 不负责执行完整拦截链

## 依赖方向

- `web -> core`
- `aop -> core`
- `event -> core`
- `pipeline -> core`
- `demo -> core/web/aop/event/pipeline`

不要让 `core` 反向依赖 demo 或 web 业务代码。
