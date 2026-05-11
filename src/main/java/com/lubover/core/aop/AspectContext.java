package com.lubover.core.aop;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

public class AspectContext {

    private final Object target;
    private final Method method;
    private final Object[] args;
    private final List<AspectInteceptor> inteceptors;
    private int index;

    public AspectContext(Object target, Method method, Object[] args, List<AspectInteceptor> inteceptors) {
        this.target = target;
        this.method = method;
        this.args = args == null ? new Object[0] : args;
        this.inteceptors = inteceptors;
        this.index = 0;
    }

    public Object next() {
        if (index < inteceptors.size()) {
            AspectInteceptor inteceptor = inteceptors.get(index++);
            return inteceptor.intercept(this);
        }

        try {
            method.setAccessible(true);
            return method.invoke(target, args);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException("Failed to invoke target method: " + method.getName(), e);
        }
    }

    public Object getTarget() {
        return target;
    }

    public Method getMethod() {
        return method;
    }

    public Object[] getArgs() {
        return args;
    }
}
