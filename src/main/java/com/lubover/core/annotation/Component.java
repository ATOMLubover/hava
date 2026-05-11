package com.lubover.core.annotation;

import com.lubover.core.component.enumeration.ComponentType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface Component {
    ComponentType type() default ComponentType.SINGLETON;
}
