package com.lubover.core.component;

import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import com.lubover.core.scanner.ClassDefination;

public final class ComponentDefinationCollector {

    private ComponentDefinationCollector() {
    }

    public static HashMap<Class<?>, ComponentDefination> collect(
            List<ClassDefination> classDefinations,
            ComponentFilter componentFilter
    ) {
        return classDefinations.stream()
                .map(ClassDefination::getClazz)
                .filter(componentFilter::match)
                .map(ComponentDefination::new)
                .collect(Collectors.toMap(
                        ComponentDefination::getClazz,
                        defination -> defination,
                        (left, right) -> left,
                        HashMap::new
                ));
    }
}
