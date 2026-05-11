package com.lubover.core.aop;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import com.lubover.core.aop.annotation.Around;
import com.lubover.core.scanner.ClassDefination;

public final class AdvisorCollector {

    private AdvisorCollector() {
    }

    public static HashMap<String, List<Advisor>> collect(
            List<ClassDefination> classDefinations,
            AspectFilter aspectFilter
    ) {
        return classDefinations.stream()
                .map(ClassDefination::getClazz)
                .filter(aspectFilter::match)
                .flatMap(aspectClass -> Arrays.stream(aspectClass.getDeclaredMethods())
                        .filter(method -> method.isAnnotationPresent(Around.class))
                        .map(method -> new Advisor(
                                aspectClass,
                                method,
                                method.getAnnotation(Around.class).value()
                        )))
                .peek(AdvisorCollector::validateAdvisor)
                .collect(Collectors.groupingBy(Advisor::getPointcut, HashMap::new, Collectors.toList()));
    }

    private static void validateAdvisor(Advisor advisor) {
        String pointcut = advisor.getPointcut();

        int separatorIndex = pointcut.lastIndexOf('.');
        if (separatorIndex <= 0 || separatorIndex == pointcut.length() - 1) {
            throw new RuntimeException("Invalid @Around pointcut: " + pointcut);
        }

        String className = pointcut.substring(0, separatorIndex);
        if (!className.contains(".")) {
            throw new RuntimeException("@Around must use full qualified class name: " + pointcut);
        }

        Class<?>[] parameters = advisor.getAspectMethod().getParameterTypes();
        if (parameters.length != 1 || parameters[0] != AspectContext.class) {
            throw new RuntimeException("Advisor method signature must be (AspectContext): " + advisor.getAspectMethod().getName());
        }
    }
}
