package com.lubover.core.aop;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class AdvisorAspectInteceptor implements AspectInteceptor {

    private final Object aspect;
    private final Method aspectMethod;

    public AdvisorAspectInteceptor(Object aspect, Method aspectMethod) {
        this.aspect = aspect;
        this.aspectMethod = aspectMethod;
    }

    @Override
    public Object intercept(AspectContext context) {
        try {
            aspectMethod.setAccessible(true);
            return aspectMethod.invoke(aspect, context);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException("Failed to invoke aspect method: " + aspectMethod.getName(), e);
        }
    }
}
