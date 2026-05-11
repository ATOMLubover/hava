package com.lubover.core.aop;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class AspectMethodChainBuilder {

    private AspectMethodChainBuilder() {
    }

    public static HashMap<Method, List<AspectInteceptor>> build(
            Class<?> componentClass,
            HashMap<String, List<Advisor>> advisorsByPointcut,
            HashMap<Class<?>, Object> aspectCache
    ) {
        HashMap<Method, List<AspectInteceptor>> methodInteceptors = new HashMap<>();
        Method[] methods = componentClass.getDeclaredMethods();

        Map<String, Long> methodNameCounts = java.util.Arrays.stream(methods)
                .collect(Collectors.groupingBy(Method::getName, Collectors.counting()));

        for (Method method : methods) {
            String pointcutKey = componentClass.getName() + "." + method.getName();
            List<Advisor> advisors = advisorsByPointcut.get(pointcutKey);
            if (advisors == null || advisors.isEmpty()) {
                continue;
            }

            if (methodNameCounts.get(method.getName()) > 1) {
                throw new RuntimeException("Overloaded method is not supported by @Around: " + pointcutKey);
            }

            List<AspectInteceptor> inteceptors = advisors.stream()
                    .map(advisor -> AspectInteceptorFactory.create(advisor, aspectCache))
                    .collect(Collectors.toList());

            methodInteceptors.put(method, inteceptors);
        }

        return methodInteceptors;
    }
}
