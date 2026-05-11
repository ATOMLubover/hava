# 分阶段实现路线

这版路线只保留当前真的要做的阶段，并且明确要求复用现有函数。

## Phase 1: 术语和注解收口

### 目标

先把名字定死，后面不再反复改。

### 必做项

1. 文档和代码统一使用 `component`
2. 文档和代码统一使用 `handler`
3. `@Autowired` 语义改成构造函数注入
4. 明确所有 component 都是 `singleton`

### 验收标准

- 文档里不再出现 `bean`、`controller`
- 不再出现字段注入设计

## Phase 2: 容器主链跑通

### 目标

围绕现有 `ApplicationContext` 跑通扫描、注册、实例化。

### 必做项

1. 完成 `scanClasses`
2. 完成 `registerDeinations`
3. 完成 `instantiateComponents`
4. 完成 `retrieveComponent`
5. 完成 `createInfra`
6. 完成 `createSingleton`

### 验收标准

- 启动后所有 singleton component 全部就绪
- `retrieveComponent(SomeType.class)` 能拿到已注册实例

## Phase 3: 构造函数注入

### 目标

只实现一种注入方式，并把它做好。

### 必做项

1. 为 `createSingleton` 增加构造函数解析
2. 支持 `@Autowired` 构造函数
3. 通过参数类型递归补齐依赖
4. 禁止字段注入分支

### 验收标准

```java
@Service
public class UserService {
}

@Handler
public class UserHandler {

    private final UserService userService;

    @Autowired
    public UserHandler(UserService userService) {
        this.userService = userService;
    }
}
```

- `UserHandler` 能正常创建
- `userService` 不为 `null`

## Phase 4: HTTP handler 路由

### 目标

让 HTTP 请求真正走到容器里的 handler。

### 必做项

1. 接入 JDK `HttpServer`
2. 实现 `Router`
3. 注册 `@Handler` 路由
4. 反射调用 handler 方法

### 验收标准

- 访问指定路径能命中 handler
- handler 实例来自容器，而不是手动创建

## Phase 5: 在主链上追加扩展点

### 目标

只有在前四阶段稳定后，才考虑 AOP、事件、过滤链。

### 约束

- 代理逻辑通过 `tryProxy(...)` 挂入
- 不引入第二套实例化入口
- 不破坏 singleton-only 规则
- 不顺手加 lazy 或循环注入处理

### 当前优先级

- Phase 5 先做 AOP
- 先实现 `ClassScanner -> List<ClassDefination>`
- 再实现 `ComponentFilter + stream` 与 `AspectFilter + stream`
- 再实现 `Advisor` 元数据和局部 `HashMap<String, List<Advisor>>`
- 再实现 `AspectProxy` 的 `Map<Method, List<AspectInteceptor>>`
- 最后把 `ApplicationContext` 收口为结果容器
- 详细方案见 `06-aop-implementation.md`

## 开发顺序

1. 先完成容器主链
2. 再接 HTTP handler
3. 最后补扩展能力
