---
name: hava-style-guard
description: Enforce Hava naming and architecture conventions whenever working on Hava code, docs, plans, container logic, dependency injection, or HTTP routing. Use this skill whenever a task might accidentally introduce Spring-style terms, unsupported lifecycle features, or names that do not match the current Hava codebase.
---

# Hava Style Guard

## Core terminology

- Always say `component`, never `bean`
- Always say `handler`, never `controller`
- Keep current project names unless the user explicitly asks to rename them
- Reuse current names first: `ComponentDefination`, `scanClasses`, `registerDeinations`, `instantiateComponents`, `retrieveComponent`, `createInfra`, `createSingleton`, `tryProxy`

## Dependency injection rules

- `@Autowired` is constructor-only
- Do not design field injection
- Do not design setter injection
- Prefer one explicit constructor when a component has dependencies

## Lifecycle rules

- All user components are singleton
- All infra components are singleton
- Do not add lazy loading
- Do not add circular injection support
- Do not add circular injection detection unless the user explicitly asks for it

## Naming rules

- Do not introduce Spring-style names such as `BeanDefinition`, `getBean`, `Controller`, `BeanFactory`, `prototype`, `scope`, `lazyInit`
- Do not create a parallel API when an existing function already covers the same responsibility
- If an existing name feels wrong but the user did not ask for renaming, keep it and work around it

## AOP naming rules

- Do not use `MethodInvocation` or `MethodInterceptor`
- Use Hava names instead: `AspectContext`, `AspectInteceptor`, `Advisor`, `AdvisorMatcher`
- `AspectInteceptor` is the chain unit, not the proxy creator
- Use `AspectProxyHandler` for JDK `InvocationHandler`
- Use `AspectProxyCreator` for returning proxy objects
- AOP collection belongs to scan stage via registered scanners
- Use `Scanner`, `ComponentScanner`, and `AdvisorScanner` in `ApplicationContext`
- Use `@Aspect` for aspect classes
- Use `@Around("Class.method")` string pointcuts
- Aspect classes are NOT components and are instantiated separately from component singletons

## Planning and editing rules

1. Read the current code before proposing names or structure
2. Map new behavior onto existing functions first
3. Keep changes minimal and direct
4. If naming or architecture is ambiguous, ask the user one short question
5. Keep plans concise and remove generic framework filler
