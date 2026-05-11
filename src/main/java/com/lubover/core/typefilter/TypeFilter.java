package com.lubover.core.typefilter;

@FunctionalInterface
public interface TypeFilter{
    
    boolean match(Class<?> clazz);
}
