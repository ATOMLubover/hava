# Application 与 ApplicationContext 全流程

这部分是整个项目的重点。

你的答辩主线应该始终围绕一句话展开：

> `Application` 是启动入口，`ApplicationContext` 是框架引擎，它负责把“类”变成“可运行的对象网络”。

## 1. 两者职责分工

### 1.1 `Application`

`Application` 的职责要非常薄，只做启动编排：

1. 接收启动类 `primarySource`
2. 推导 base package
3. 创建 `ApplicationContext`
4. 调用 `context.refresh()`
5. 返回 context 或启动完成后的 app

建议接口：

```java
public final class Application {

    public static ApplicationContext run(Class<?> primarySource, String[] args) {
        ApplicationContext context = new ApplicationContext(primarySource, args);
        context.refresh();
        return context;
    }
}
```

### 1.2 `ApplicationContext`

`ApplicationContext` 是单例容器 + 启动引擎 + 运行时注册中心。

它至少要管理下面几类状态：

```java
public class ApplicationContext {

    private final Class<?> primarySource;
    private final String[] args;

    private final Map<String, BeanDefinition> beanDefinitions = new LinkedHashMap<>();
    private final Map<String, Object> singletonObjects = new LinkedHashMap<>();
    private final Set<String> beansCurrentlyInCreation = new LinkedHashSet<>();

    private final Environment environment = new Environment();

    private boolean refreshed;
}
```

核心思想：

- `beanDefinitions` 存“应该如何创建”
- `singletonObjects` 存“已经创建好的实例”
- `beansCurrentlyInCreation` 存“正在创建中的 bean”，用于循环依赖检测

## 2. 第一版只做 singleton，全流程仍然完整

这次作业完全可以只支持 singleton，但流程必须完整。

生命周期如下：

1. 扫描
2. 注册定义
3. 预实例化 singleton
4. 依赖注入
5. AOP 代理包装
6. 配置绑定
7. 监听器注册
8. 路由注册
9. 启动 WebServer

这里的关键点是：

- 即使只有 singleton，容器也仍然是完整的
- 不支持循环依赖没有问题，但必须在创建期检测并明确报错

## 3. `refresh()` 的完整步骤

建议 `ApplicationContext.refresh()` 按固定顺序实现：

```java
public void refresh() {
    prepareContext();
    loadEnvironment();
    scanAndRegisterBeanDefinitions();
    registerInfrastructureBeans();
    preInstantiateSingletons();
    registerEventListeners();
    registerRoutes();
    startWebServer();
    finishRefresh();
}
```

每一步具体含义如下。

### 3.1 `prepareContext()`

职责：

- 检查 context 是否已刷新，防止重复 refresh
- 解析主启动类上的 `@HavaApplication`
- 计算扫描根包

建议规则：

- 默认取 `primarySource.getPackageName()` 作为 base package
- 如果 `@HavaApplication(scanBasePackages = {...})` 明确指定，则使用指定值

### 3.2 `loadEnvironment()`

职责：

- 读取 `application.properties`
- 如果你愿意，也可以同时支持 `application.yaml`
- 把配置保存到 `Environment`

注意：

- 配置加载要发生在 bean 创建之前
- 因为后面 `@ConfigurationProperties` 绑定依赖它

### 3.3 `scanAndRegisterBeanDefinitions()`

职责：

1. 扫描 base package 下的 class
2. 筛选带组件注解的 class
3. 解析成 `BeanDefinition`
4. 注册进 `beanDefinitions`

组件注解建议包括：

- `@Component`
- `@Service`
- `@Controller`

`BeanDefinition` 第一版最少包含：

```java
public class BeanDefinition {
    private final String beanName;
    private final Class<?> beanClass;
    private final boolean singleton;
    private final boolean configurationProperties;
    private final String configurationPrefix;
}
```

### 3.4 `registerInfrastructureBeans()`

职责：

- 把框架自身需要的对象也放进容器

建议第一版注入的基础设施 bean：

- `ApplicationContext` 自己
- `Environment`
- `ApplicationEventPublisher`
- `Router`
- `WebServer`
- `ProxyFactory`

这样做的好处：

- 框架各模块也走容器管理
- 所有模块共享统一创建方式

### 3.5 `preInstantiateSingletons()`

职责：

- 遍历所有 `BeanDefinition`
- 对 singleton bean 调用 `getBean(beanName)`

这一步会真正触发创建流程。

### 3.6 `registerEventListeners()`

职责：

- 找出实现了 `ApplicationListener<T>` 的 bean
- 或者找出带 `@EventListener` 的方法
- 注册到事件发布器中

### 3.7 `registerRoutes()`

职责：

- 找出 `@Controller` bean
- 扫描其 `@GetMapping` / `@PostMapping` 方法
- 生成 `RouteDefinition`
- 注册到 `Router`

### 3.8 `startWebServer()`

职责：

- 从配置中读取端口
- 启动 JDK `HttpServer`
- 统一把请求交给 `Router.dispatch()`

### 3.9 `finishRefresh()`

职责：

- 标记 `refreshed = true`
- 发布 `ContextRefreshedEvent`

## 4. `getBean()` 才是容器真正的核心

容器核心不是扫描，而是 `getBean()` 的递归创建逻辑。

推荐实现骨架：

```java
public Object getBean(String beanName) {
    Object singleton = singletonObjects.get(beanName);
    if (singleton != null) {
        return singleton;
    }

    if (beansCurrentlyInCreation.contains(beanName)) {
        throw new BeanCreationException("Circular dependency detected: " + beanName);
    }

    BeanDefinition definition = beanDefinitions.get(beanName);
    if (definition == null) {
        throw new NoSuchBeanException(beanName);
    }

    beansCurrentlyInCreation.add(beanName);
    try {
        Object bean = createBean(definition);
        singletonObjects.put(beanName, bean);
        return bean;
    } finally {
        beansCurrentlyInCreation.remove(beanName);
    }
}
```

这里最重要的不是代码量，而是这个时序：

1. 先查单例池
2. 再查是否正在创建，防止递归死循环
3. 再查定义信息
4. 进入创建流程
5. 创建成功后放入单例池

## 5. `createBean()` 的推荐细化步骤

建议拆成下面的固定子步骤：

```java
private Object createBean(BeanDefinition definition) {
    Object instance = instantiateBean(definition);
    bindConfigurationPropertiesIfNecessary(instance, definition);
    injectFields(instance);
    instance = wrapIfNecessary(instance, definition);
    return instance;
}
```

### 5.1 `instantiateBean()`

第一版建议：

- 只支持无参构造
- 通过反射创建实例

```java
Constructor<?> constructor = beanClass.getDeclaredConstructor();
constructor.setAccessible(true);
return constructor.newInstance();
```

后面如果要增强，可以再支持构造器注入，但第一版先不要扩散复杂度。

### 5.2 `bindConfigurationPropertiesIfNecessary()`

如果 bean 类上有：

```java
@ConfigurationProperties(prefix = "server")
```

则从 `Environment` 中读取：

- `server.port`
- `server.host`

再用反射写入 bean 字段。

### 5.3 `injectFields()`

这是 DI 的关键步骤。

规则建议如下：

1. 找出所有带 `@Autowired` 的字段
2. 用字段类型查找依赖 bean
3. 调用 `getBean(depType)` 递归创建依赖
4. 反射注入到字段中

伪代码：

```java
for (Field field : bean.getClass().getDeclaredFields()) {
    if (!field.isAnnotationPresent(Autowired.class)) {
        continue;
    }
    Object dependency = getBean(field.getType());
    field.setAccessible(true);
    field.set(bean, dependency);
}
```

### 5.4 `wrapIfNecessary()`

职责：

- 判断当前 bean 是否命中 AOP 条件
- 如果命中，则返回代理对象
- 如果未命中，则返回原对象

注意：

- 单例池里最终应保存“最终可用对象”
- 对被 AOP 代理的 bean 来说，这个对象应当是代理而不是原始对象

## 6. `getBean(Class<?>)` 如何做类型查找

这一步很关键，因为字段注入通常按类型找。

### 6.1 第一版规则

1. 如果有 bean 的 `beanClass == requiredType`，直接返回
2. 如果没有，找 `requiredType.isAssignableFrom(beanClass)` 的候选者
3. 如果候选者为 1，返回它
4. 如果候选者为 0，抛异常
5. 如果候选者大于 1，抛异常

这样已经足够完成课程项目。

### 6.2 为什么不要一开始就做复杂命名注入

因为第一版项目的目标是：

- 先把容器主链跑通
- 先把“自动查找依赖”做对
- 不要太早进入 `@Qualifier`、优先级、条件装配等复杂分支

## 7. 不处理循环依赖，但必须能检测出来

你已经明确说了暂时不解决循环依赖，这完全可以。

但是必须做到两点：

1. 发现循环依赖时不死循环
2. 报错信息可以解释问题

推荐维护：

- `Set<String> beansCurrentlyInCreation`
- 或 `Deque<String> creationStack`

如果想让报错更清楚，可以输出创建链：

```text
Circular dependency detected: userController -> userService -> auditService -> userService
```

这会让答辩效果非常好，因为说明你知道自己“没支持什么”，也知道“为什么没支持”。

## 8. `ApplicationContext` 的建议类图

```mermaid
classDiagram
    class ApplicationContext {
        -Class primarySource
        -String[] args
        -Map~String, BeanDefinition~ beanDefinitions
        -Map~String, Object~ singletonObjects
        -Set~String~ beansCurrentlyInCreation
        -Environment environment
        +refresh()
        +getBean(String name) Object
        +getBean(Class type) Object
        -createBean(BeanDefinition definition) Object
        -instantiateBean(BeanDefinition definition) Object
        -injectFields(Object bean)
        -wrapIfNecessary(Object bean, BeanDefinition definition) Object
    }

    class BeanDefinition {
        +String beanName
        +Class beanClass
        +boolean singleton
        +String configurationPrefix
    }

    class Environment {
        +String getProperty(String key)
        +Map~String, String~ getSubProperties(String prefix)
    }

    class ProxyFactory {
        +Object wrapIfNecessary(Object bean)
    }

    ApplicationContext --> BeanDefinition
    ApplicationContext --> Environment
    ApplicationContext --> ProxyFactory
```

## 9. `ApplicationContext` 的调用链图

```mermaid
sequenceDiagram
    participant App as Application
    participant Ctx as ApplicationContext
    participant Def as BeanDefinitionRegistry
    participant Bean as UserController
    participant Dep as UserService

    App->>Ctx: refresh()
    Ctx->>Def: register bean definitions
    Ctx->>Ctx: preInstantiateSingletons()
    Ctx->>Ctx: getBean("userController")
    Ctx->>Bean: instantiateBean()
    Ctx->>Ctx: injectFields(userController)
    Ctx->>Ctx: getBean(UserService.class)
    Ctx->>Dep: instantiateBean()
    Ctx->>Dep: injectFields()
    Dep-->>Ctx: ready
    Ctx->>Bean: field.set(userService)
    Bean-->>Ctx: ready
```

## 10. 推荐最小落地版本

如果你只想先把重点做稳，第一版 `ApplicationContext` 只实现下面这些功能就够：

1. 扫描带 `@Component` / `@Service` / `@Controller` 的类
2. 注册 `BeanDefinition`
3. 只支持 singleton
4. 只支持无参构造
5. 支持 `@Autowired` 字段注入
6. 支持按类型查找 bean
7. 检测循环依赖并报错
8. 支持 `@ConfigurationProperties`
9. 为后续 AOP、事件、路由预留 hook

这 9 点完成后，你的容器骨架就已经成立了。

## 11. 实现上的关键取舍

答辩时建议明确讲出这几个取舍：

1. 第一版只做 singleton，因为这是最能体现 IOC 核心的作用域
2. 第一版只做字段注入，因为题目明确要求字段注入，且实现成本最低
3. 第一版不解决循环依赖，但提供检测机制，避免容器失控
4. 第一版 AOP 只支持接口代理，用 JDK 动态代理满足课程要求
5. HTTP 层使用 JDK `HttpServer`，把精力集中在框架机制，而不是底层协议解析

这些取舍都很合理，而且很适合课程项目。
