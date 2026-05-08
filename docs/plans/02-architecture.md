# 总体架构与模块划分

## 1. 总体设计原则

Hava 的核心原则是：

- `Application` 只负责启动，不承担复杂业务逻辑
- `ApplicationContext` 是唯一容器核心，负责 orchestrate 全部生命周期
- 其余模块尽量围绕容器工作，而不是各自独立启动
- HTTP 层只是容器中的一个基础设施模块

## 2. 推荐包结构

```text
com.lubover
├── core
│   ├── annotation
│   ├── application
│   ├── bean
│   ├── scan
│   ├── inject
│   └── config
├── aop
│   ├── annotation
│   ├── interceptor
│   └── proxy
├── event
├── pipeline
├── web
│   ├── annotation
│   ├── server
│   ├── route
│   ├── handler
│   └── adapter
└── demo
```

说明：

- `core` 放最基础的容器能力
- `aop`、`event`、`pipeline`、`web` 都依赖 `core`
- `demo` 是用户应用，不应该反向被框架核心依赖

## 3. 核心模块职责

### 3.1 `core.annotation`

建议先实现这些注解：

- `@Component`
- `@Service`
- `@Controller`
- `@Autowired`
- `@ConfigurationProperties`
- `@HavaApplication`

这些注解负责给容器提供元信息。

### 3.2 `core.bean`

核心对象：

- `BeanDefinition`
- `BeanReference`
- `BeanCreationException`

`BeanDefinition` 是容器内部的“bean 元数据快照”，后续扫描、创建、注入都围绕它进行。

### 3.3 `core.application`

核心对象：

- `Application`
- `ApplicationContext`
- `ApplicationArguments`

职责：

- 接收启动类
- 确定扫描根包
- 初始化环境
- 刷新容器
- 启动 WebServer

### 3.4 `core.scan`

核心对象：

- `ClassPathScanner`
- `ComponentCandidateResolver`

职责：

- 扫描 base package 下的 class
- 判断哪些 class 应注册为 bean
- 提取注解信息，转成 `BeanDefinition`

### 3.5 `core.inject`

核心对象：

- `DependencyInjector`
- `DependencyResolver`

职责：

- 找出带 `@Autowired` 的字段
- 根据字段类型从容器中获取依赖
- 通过反射注入

### 3.6 `core.config`

核心对象：

- `Environment`
- `PropertiesLoader`
- `YamlLoader`
- `ConfigurationBinder`

职责：

- 读取配置文件
- 平铺 key-value
- 将前缀配置绑定到对象字段

### 3.7 `aop`

核心对象：

- `MethodInterceptor`
- `MethodInvocation`
- `ProxyFactory`
- `Advisor`

职责：

- 判断 bean 是否需要增强
- 生成 JDK 动态代理
- 执行拦截器链

### 3.8 `event`

核心对象：

- `ApplicationEvent`
- `ApplicationListener<T>`
- `EventListenerRegistry`
- `SimpleEventPublisher`

职责：

- 注册监听器
- 发布事件
- 广播给匹配类型的监听器

### 3.9 `pipeline`

核心对象：

- `FilterChain<T>`
- `Filter<T>`
- `PipelineContext`

职责：

- 提供函数式扩展点
- 体现“可组合能力”
- 可用于 Web 请求预处理、审计上下文组装等

### 3.10 `web`

核心对象：

- `WebServer`
- `Router`
- `RouteDefinition`
- `HandlerMethod`
- `RequestAdapter`
- `ResponseWriter`

职责：

- 启动 JDK `HttpServer`
- 注册路由
- 将请求分发给 Controller
- 将返回值转换成 HTTP 响应

## 4. 推荐核心类图

```mermaid
classDiagram
    class Application {
        +run(Class primarySource, String[] args) ApplicationContext
    }

    class ApplicationContext {
        -Map~String, BeanDefinition~ beanDefinitions
        -Map~String, Object~ singletonObjects
        -Set~String~ beansCurrentlyInCreation
        -Environment environment
        +refresh()
        +getBean(Class type) Object
        +getBean(String name) Object
        +registerBeanDefinition(BeanDefinition definition)
    }

    class BeanDefinition {
        +String beanName
        +Class beanClass
        +boolean singleton
        +String configPrefix
    }

    class ClassPathScanner {
        +scan(String basePackage) List~Class~
    }

    class DependencyInjector {
        +injectFields(Object bean, ApplicationContext context)
    }

    class ProxyFactory {
        +wrapIfNecessary(Object bean, BeanDefinition definition, ApplicationContext context) Object
    }

    class SimpleEventPublisher {
        +publish(ApplicationEvent event)
    }

    class WebServer {
        +start(ApplicationContext context)
    }

    class Router {
        +registerRoutes(ApplicationContext context)
        +dispatch(HavaRequest request, HavaResponse response)
    }

    Application --> ApplicationContext
    ApplicationContext --> ClassPathScanner
    ApplicationContext --> DependencyInjector
    ApplicationContext --> ProxyFactory
    ApplicationContext --> SimpleEventPublisher
    ApplicationContext --> WebServer
    WebServer --> Router
```

## 5. 启动时序图

```mermaid
sequenceDiagram
    participant Main
    participant Application
    participant Context as ApplicationContext
    participant Scanner as ClassPathScanner
    participant Web as WebServer

    Main->>Application: run(App.class, args)
    Application->>Context: new ApplicationContext(primarySource, args)
    Application->>Context: refresh()
    Context->>Scanner: scan(basePackage)
    Scanner-->>Context: component classes
    Context->>Context: register BeanDefinition
    Context->>Context: instantiate singleton beans
    Context->>Context: inject dependencies
    Context->>Context: wrap proxies if necessary
    Context->>Context: register listeners and routes
    Context->>Web: start()
    Web-->>Application: server started
```

## 6. 建议的依赖方向

只允许下面的依赖方向：

- `web -> core`
- `aop -> core`
- `event -> core`
- `pipeline -> core`
- `demo -> web/core/aop/event/pipeline`

不要让：

- `core` 依赖 `web`
- `core` 依赖 `demo`
- `event` 反向依赖 `web`

否则容器会被 HTTP 绑死，不利于答辩时说明“框架核心是通用容器”。

## 7. 当前代码的调整建议

当前仓库里已经有：

- `Application`
- `ApplicationContext`
- `ComponentDefination`

建议尽快做两件事：

1. 把 `ComponentDefination` 更名为 `BeanDefinition`
2. 把 `ApplicationContext` 从“只放 Map 的类”提升为真正的启动核心

原因：

- `BeanDefinition` 是更标准也更容易讲清楚的名字
- 后续所有模块都会围绕 `ApplicationContext` 展开，早期命名越稳，后面越不容易重构混乱
