package com.lubover.core.component;

import com.lubover.core.annotation.Component;
import com.lubover.core.annotation.Handler;
import com.lubover.core.annotation.Service;
import com.lubover.core.typefilter.TypeFilter;

public class ComponentFilter implements TypeFilter {
   
    @Override
    public boolean match(Class<?> clazz) {
        return clazz.isAnnotationPresent(Component.class)
                || clazz.isAnnotationPresent(Service.class)
                || clazz.isAnnotationPresent(Handler.class);
    }
}
