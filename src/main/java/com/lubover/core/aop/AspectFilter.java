package com.lubover.core.aop;

import com.lubover.core.aop.annotation.Aspect;
import com.lubover.core.typefilter.TypeFilter;

public class AspectFilter implements TypeFilter {
    
    @Override
    public boolean match(Class<?> clazz) {
        return clazz.isAnnotationPresent(Aspect.class);
    }
}
