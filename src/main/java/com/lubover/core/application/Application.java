package com.lubover.core.application;

import java.util.HashMap;
import java.util.List;

import com.lubover.core.aop.Advisor;
import com.lubover.core.aop.AdvisorCollector;
import com.lubover.core.aop.AspectFilter;
import com.lubover.core.component.ComponentAssembler;
import com.lubover.core.component.ComponentDefination;
import com.lubover.core.component.ComponentDefinationCollector;
import com.lubover.core.component.ComponentFilter;
import com.lubover.core.scanner.ClassDefination;
import com.lubover.core.scanner.ClassScanner;

public class Application {

    public static ApplicationContext run(String basePackage) {
        ClassScanner classScanner = new ClassScanner();
        ComponentFilter componentFilter = new ComponentFilter();
        AspectFilter aspectFilter = new AspectFilter();

        List<ClassDefination> classDefinations = classScanner.scan(basePackage);

        HashMap<Class<?>, ComponentDefination> componentDefinations = ComponentDefinationCollector.collect(
                classDefinations,
                componentFilter
        );

        HashMap<String, List<Advisor>> advisorsByPointcut = AdvisorCollector.collect(classDefinations, aspectFilter);

        HashMap<Class<?>, Object> aspectCache = new HashMap<>();
        HashMap<Class<?>, Object> components = ComponentAssembler.assemble(
                componentDefinations,
                advisorsByPointcut,
                aspectCache
        );

        return new ApplicationContext(componentDefinations, components);
    }
}
