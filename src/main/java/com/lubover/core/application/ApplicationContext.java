package com.lubover.core.application;

import java.util.HashMap;

import com.lubover.core.component.ComponentDefination;
import com.lubover.core.component.ComponentResolver;

public class ApplicationContext {

    private final HashMap<Class<?>, ComponentDefination> componentDefinations;
    private final HashMap<Class<?>, Object> components;

    public ApplicationContext(
            HashMap<Class<?>, ComponentDefination> componentDefinations,
            HashMap<Class<?>, Object> components
    ) {
        this.componentDefinations = componentDefinations;
        this.components = components;
    }

    public Object retrieveComponent(Class<?> clazz) {
        Class<?> componentClass = ComponentResolver.resolveComponentClass(clazz, componentDefinations);
        Object component = components.get(componentClass);

        if (component == null) {
            throw new RuntimeException("Component is not initialized: " + componentClass.getName());
        }

        return component;
    }
}
