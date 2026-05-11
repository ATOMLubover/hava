package com.lubover.core.instantiator;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.function.Function;

import com.lubover.core.annotation.Autowired;
import com.lubover.core.component.ComponentDefination;

public final class SingletonInstantiator {

    private SingletonInstantiator() {
    }

    public static Object instantiate(ComponentDefination defination, Function<Class<?>, Object> retrieveComponent) {
        Class<?> clazz = defination.getClazz();
        Constructor<?> constructor = resolveConstructor(clazz);
        Object[] args = resolveConstructorArguments(constructor, retrieveComponent);

        try {
            constructor.setAccessible(true);
            return constructor.newInstance(args);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException("Failed to instantiate component: " + clazz.getName(), e);
        }
    }

    private static Constructor<?> resolveConstructor(Class<?> clazz) {
        Constructor<?>[] constructors = clazz.getDeclaredConstructors();
        Constructor<?> autowiredConstructor = null;

        for (Constructor<?> constructor : constructors) {
            if (constructor.isAnnotationPresent(Autowired.class)) {
                if (autowiredConstructor != null) {
                    throw new RuntimeException("Multiple @Autowired constructors found in " + clazz.getName());
                }
                autowiredConstructor = constructor;
            }
        }

        if (autowiredConstructor != null) {
            return autowiredConstructor;
        }

        try {
            return clazz.getDeclaredConstructor();
        } catch (NoSuchMethodException e) {
            throw new RuntimeException("No default constructor and no @Autowired constructor in " + clazz.getName(), e);
        }
    }

    private static Object[] resolveConstructorArguments(
            Constructor<?> constructor,
            Function<Class<?>, Object> retrieveComponent
    ) {
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] args = new Object[parameterTypes.length];

        for (int i = 0; i < parameterTypes.length; i++) {
            args[i] = retrieveComponent.apply(parameterTypes[i]);
        }

        return args;
    }
}
