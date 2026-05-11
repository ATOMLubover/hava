# Application 与 ApplicationContext

## 职责分层

- `Application` 负责完整启动编排
- `ApplicationContext` 只保存最终 component 结果并提供检索

## `Application` 启动主链

1. `ClassScanner.scan(basePackage)` 得到 `List<ClassDefination>`
2. `ComponentFilter + stream` 生成 `HashMap<Class<?>, ComponentDefination>`
3. `AspectFilter + stream` 生成局部 `HashMap<String, List<Advisor>>`
4. 遍历 component definitions（stream）
5. 每个 component：创建原始实例后立刻 `tryProxy`
6. 得到最终 `HashMap<Class<?>, Object> components`
7. 构造 `ApplicationContext(componentDefinations, components)`

## `ApplicationContext` 保留状态

```java
HashMap<Class<?>, ComponentDefination> componentDefinations;
HashMap<Class<?>, Object> components;
```

## `ApplicationContext` 检索规则

- 先按精确类匹配
- 找不到再按可赋值关系匹配
- 依旧保证多实现冲突时报错

## 约束

- advisor 不进 `ApplicationContext`
- advisor map 只允许在 `Application` 启动函数内作为局部变量存在
- `ApplicationContext` 不负责扫描、不负责实例化、不负责代理构建
