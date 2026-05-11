package com.lubover.core.aop;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.lang.reflect.Proxy;

// AspectProxy 不是工厂类，但是它是一个 target 的代理类
public class AspectProxy implements InvocationHandler {

    private final Object target;
    private final HashMap<Method, List<AspectInteceptor>> methodAspects;

    public AspectProxy(Object target, HashMap<Method, List<AspectInteceptor>> methodAspects) {
        this.target = target;
        this.methodAspects = methodAspects;
    }

    public static Object create(Object target, HashMap<Method, List<AspectInteceptor>> methodAspects) {
        Class<?>[] interfaces = target.getClass().getInterfaces();
        if (interfaces.length == 0) {
            return target;
        }

        return Proxy.newProxyInstance(
                target.getClass().getClassLoader(),
                interfaces,
                new AspectProxy(target, methodAspects)
        );
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) {
        List<AspectInteceptor> inteceptors = methodAspects.get(method);
        if (inteceptors == null || inteceptors.isEmpty()) {
            AspectContext context = new AspectContext(target, method, args, List.of());
            return context.next();
        }

        AspectContext context = new AspectContext(target, method, args, inteceptors);
        return context.next();
    }
}
