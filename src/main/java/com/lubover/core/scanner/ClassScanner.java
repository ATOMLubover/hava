package com.lubover.core.scanner;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

public class ClassScanner {
    public List<ClassDefination> scan(String basePackage) {
        if (basePackage == null || basePackage.isBlank()) {
            return List.of();
        }

        String packagePath = basePackage.replace('.', '/');
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        List<ClassDefination> classDefinations = new ArrayList<>();

        try {
            Enumeration<URL> resources = classLoader.getResources(packagePath);
            while (resources.hasMoreElements()) {
                URL resource = resources.nextElement();
                if (!"file".equals(resource.getProtocol())) {
                    continue;
                }

                String decodedPath = URLDecoder.decode(resource.getPath(), StandardCharsets.UTF_8);
                File root = new File(decodedPath);
                scanDirectory(root, basePackage, classDefinations);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to scan package: " + basePackage, e);
        }

        return classDefinations;
    }

    private void scanDirectory(File current, String currentPackage, List<ClassDefination> classDefinations) {
        if (current == null || !current.exists()) {
            return;
        }

        File[] files = current.listFiles();
        if (files == null) {
            return;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                scanDirectory(file, currentPackage + "." + file.getName(), classDefinations);
                continue;
            }

            String fileName = file.getName();
            if (!fileName.endsWith(".class") || fileName.contains("$")) {
                continue;
            }

            String className = currentPackage + "." + fileName.substring(0, fileName.length() - 6);

            try {
                Class<?> clazz = Class.forName(className);
                classDefinations.add(new ClassDefination(clazz));
            } catch (ClassNotFoundException e) {
                throw new RuntimeException("Failed to load class: " + className, e);
            }
        }
    }
}
