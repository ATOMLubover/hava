package com.lubover.core.aop;

import java.lang.reflect.Method;

public class Advisor {

    private final Class<?> aspectClass;
    private final Method aspectMethod;
    private final String pointcut;

    public Advisor(Class<?> aspectClass, Method aspectMethod, String pointcut) {
        this.aspectClass = aspectClass;
        this.aspectMethod = aspectMethod;
        this.pointcut = pointcut;
    }

    public Class<?> getAspectClass() {
        return aspectClass;
    }

    public Method getAspectMethod() {
        return aspectMethod;
    }

    public String getPointcut() {
        return pointcut;
    }
}
