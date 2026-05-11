package com.lubover.core.component;

import com.lubover.core.annotation.Component;
import com.lubover.core.component.enumeration.ComponentType;

// Singleton Component 生命周期：
// 扫描 - 注册 - 实例化 - 注入

public class ComponentDefination {
    private final Class<?> clazz;
    private final ComponentType type;

    public ComponentDefination(Class<?> clazz) {
        this.clazz = clazz;
        Component component = clazz.getAnnotation(Component.class);
        this.type = component == null ? ComponentType.SINGLETON : component.type();
    }

    public Class<?> getClazz() {
        return clazz;
    }

    public ComponentType getType() {
        return type;
    }

    public boolean supports(Class<?> requiredType) {
        return requiredType.isAssignableFrom(clazz);
    }
}
