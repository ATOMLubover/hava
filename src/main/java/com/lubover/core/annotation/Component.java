package com.lubover.core.annotation;

import com.lubover.core.component.enumeration.ComponentType;

public @interface Component {
    ComponentType type() default ComponentType.SINGLETON;
}
