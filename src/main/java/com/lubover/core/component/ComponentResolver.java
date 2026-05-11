package com.lubover.core.component;

import java.util.HashMap;

public final class ComponentResolver {

    private ComponentResolver() {
    }

    public static Class<?> resolveComponentClass(
            Class<?> requiredType,
            HashMap<Class<?>, ComponentDefination> componentDefinations
    ) {
        if (componentDefinations.containsKey(requiredType)) {
            return requiredType;
        }

        Class<?> matchedClass = null;
        for (ComponentDefination defination : componentDefinations.values()) {
            if (!defination.supports(requiredType)) {
                continue;
            }

            if (matchedClass != null) {
                throw new RuntimeException("Multiple components match type: " + requiredType.getName());
            }

            matchedClass = defination.getClazz();
        }

        if (matchedClass == null) {
            throw new RuntimeException("Component not found: " + requiredType.getName());
        }

        return matchedClass;
    }
}
