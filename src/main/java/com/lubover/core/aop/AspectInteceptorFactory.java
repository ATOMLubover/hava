package com.lubover.core.aop;

import java.util.HashMap;

public final class AspectInteceptorFactory {

    private AspectInteceptorFactory() {
    }

    public static AspectInteceptor create(Advisor advisor, HashMap<Class<?>, Object> aspectCache) {
        Object aspect = aspectCache.computeIfAbsent(advisor.getAspectClass(), AspectInteceptorFactory::createAspectInstance);
        return new AdvisorAspectInteceptor(aspect, advisor.getAspectMethod());
    }

    private static Object createAspectInstance(Class<?> aspectClass) {
        try {
            return aspectClass.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Aspect must have default constructor: " + aspectClass.getName(), e);
        }
    }
}
