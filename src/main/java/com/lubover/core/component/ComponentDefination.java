package com.lubover.core.component;

import com.lubover.core.component.enumeration.ComponentType;

// Singleton Component 生命周期：
// 扫描 - 注册 - 实例化 - 注入

public class ComponentDefination {
    private Class<?> clazz;
    private ComponentType type;

    public ComponentDefination(Class<?> clazz) {
        this.clazz = clazz;
    }
    
    public ComponentType getType() {
        return type;
    }
}
