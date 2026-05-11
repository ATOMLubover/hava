package com.lubover.core.component;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import com.lubover.core.aop.Advisor;
import com.lubover.core.aop.AspectInteceptor;
import com.lubover.core.aop.AspectMethodChainBuilder;
import com.lubover.core.aop.AspectProxy;
import com.lubover.core.instantiator.SingletonInstantiator;

public final class ComponentAssembler {

    private ComponentAssembler() {
    }

    public static HashMap<Class<?>, Object> assemble(
            HashMap<Class<?>, ComponentDefination> componentDefinations,
            HashMap<String, List<Advisor>> advisorsByPointcut,
            HashMap<Class<?>, Object> aspectCache
    ) {
        HashMap<Class<?>, Object> rawComponents = new HashMap<>();
        HashMap<Class<?>, Object> components = new HashMap<>();
        HashSet<Class<?>> creating = new HashSet<>();

        componentDefinations.values().stream()
                .forEach(defination -> createCompleteComponent(
                        defination,
                        componentDefinations,
                        advisorsByPointcut,
                        aspectCache,
                        rawComponents,
                        components,
                        creating
                ));

        return components;
    }

    private static Object createCompleteComponent(
            ComponentDefination defination,
            HashMap<Class<?>, ComponentDefination> componentDefinations,
            HashMap<String, List<Advisor>> advisorsByPointcut,
            HashMap<Class<?>, Object> aspectCache,
            HashMap<Class<?>, Object> rawComponents,
            HashMap<Class<?>, Object> components,
            HashSet<Class<?>> creating
    ) {
        Class<?> componentClass = defination.getClazz();

        if (components.containsKey(componentClass)) {
            return components.get(componentClass);
        }

        if (creating.contains(componentClass)) {
            throw new RuntimeException("Circular component creation: " + componentClass.getName());
        }

        creating.add(componentClass);

        Object raw = SingletonInstantiator.instantiate(
                defination,
                requiredType -> retrieveDependency(
                        requiredType,
                        componentDefinations,
                        advisorsByPointcut,
                        aspectCache,
                        rawComponents,
                        components,
                        creating
                )
        );

        rawComponents.put(componentClass, raw);

        HashMap<Method, List<AspectInteceptor>> methodInteceptors = AspectMethodChainBuilder.build(
                componentClass,
                advisorsByPointcut,
                aspectCache
        );

        Object completed = tryProxy(raw, methodInteceptors);
        components.put(componentClass, completed);

        creating.remove(componentClass);
        return completed;
    }

    private static Object retrieveDependency(
            Class<?> requiredType,
            HashMap<Class<?>, ComponentDefination> componentDefinations,
            HashMap<String, List<Advisor>> advisorsByPointcut,
            HashMap<Class<?>, Object> aspectCache,
            HashMap<Class<?>, Object> rawComponents,
            HashMap<Class<?>, Object> components,
            HashSet<Class<?>> creating
    ) {
        Class<?> componentClass = ComponentResolver.resolveComponentClass(requiredType, componentDefinations);
        ComponentDefination defination = componentDefinations.get(componentClass);

        createCompleteComponent(
                defination,
                componentDefinations,
                advisorsByPointcut,
                aspectCache,
                rawComponents,
                components,
                creating
        );

        if (requiredType.isInterface()) {
            Object dependency = components.get(componentClass);
            if (dependency != null && requiredType.isInstance(dependency)) {
                return dependency;
            }
        }

        Object raw = rawComponents.get(componentClass);
        if (raw != null && requiredType.isInstance(raw)) {
            return raw;
        }

        Object dependency = components.get(componentClass);
        if (dependency != null && requiredType.isInstance(dependency)) {
            return dependency;
        }

        throw new RuntimeException("Dependency is not assignable: " + requiredType.getName());
    }

    private static Object tryProxy(Object raw, HashMap<Method, List<AspectInteceptor>> methodInteceptors) {
        if (methodInteceptors.isEmpty()) {
            return raw;
        }

        return AspectProxy.create(raw, methodInteceptors);
    }
}
