package com.lubover.core.application;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.lubover.core.component.ComponentDefination;

public class ApplicationContext {

    // singletons 存储所有已经实例化的单例对象
    Map<Class<?>, Object> singletons = new HashMap<>();

    // definations 存储所有组件的定义信息
    Map<Class<?>, ComponentDefination> definations = new HashMap<>();

    public ApplicationContext(String basePackage) {
        // 扫描指定包下的所有类，找到被 @Component 注解标记的类，
        // 并将它们的定义信息注册到容器中
        List<Class<?>> componentClasses = scanClasses(basePackage);

        // 将扫描到的组件定义注册到容器中
        // 暂时先不处理实例化
        registerDeinations(componentClasses);

        // 最后在处理实例化
        // TODO：暂时不处理循环依赖问题
        instantiateComponents();
    }

    List<Class<?>> scanClasses(String basePackage) {
        
    }

    void registerDeinations(List<Class<?>> componentClasses) {
        // 将扫描到的组件定义注册到容器中
        for (Class<?> clazz : componentClasses) {
            // 创建 ComponentDefination 对象，并存储到 definations 中
            ComponentDefination defination = new ComponentDefination(clazz);
            definations.put(clazz, defination);
        }
    }

    void instantiateComponents() {
        // 实例化所有单例组件并存储
        for (Map.Entry<Class<?>, ComponentDefination> entry : definations.entrySet()) {
            Class<?> clazz = entry.getKey();
            ComponentDefination defination = entry.getValue();

            // 这里只处理单例组件，暂时不处理原型组件
            switch (defination.getType()) {
                case SINGLETON:
                    
                    break;

                case PROTOTYPE:
                    // TODO: 处理原型组件的实例化
                    break;
            }
        }
    }

}
