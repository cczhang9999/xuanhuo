package com.yabo.configuration;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class RequestStatisticsConfig {


    @Autowired
    private ApplicationContext applicationContext;

    public List<String> getUri(){
        List<String> uris = getAllControllers(applicationContext);
        return uris;
    }

    private static List<String> getAllControllers(ApplicationContext ctx) {

        List<String> list = new ArrayList<>();

        String[] beanNames = ctx.getBeanDefinitionNames();
        Arrays.stream(beanNames)
                .map(ctx::getBean)
                .filter(bean -> AnnotationUtils.findAnnotation(bean.getClass(), RestController.class) != null ||
                        AnnotationUtils.findAnnotation(bean.getClass(), Controller.class) != null)
                .forEach(bean -> {
                    Class<?> clazz = bean.getClass();
                    String basePath = getBasePath(clazz);
//                    System.out.println("Controller: " + clazz.getName() + ", Base Path: " + basePath);

                    Method[] methods = clazz.getDeclaredMethods();
                    for (Method method : methods) {
                        String path = getMethodPath(method, basePath);

                        if (path != null) {
                            //  如果有v2接口，过滤掉
                            if (path.contains("/v2") || path.contains("/swagger") || path.contains("${")){
                                continue;
                            }
                            String newPath = replaceMessage(path);
                            list.add(newPath);
                            System.out.println(" - Route: " + newPath);
                        }
                    }
                });
        return list;
    }

    private static String replaceMessage(String path) {
        if (path.contains("{")){
            String newPath = path.replaceAll("\\{[^}]*\\}", "*");
            return newPath;
        }
        return path;
    }

    private static String getBasePath(Class<?> clazz) {
        RequestMapping classMapping = AnnotationUtils.findAnnotation(clazz, RequestMapping.class);
        if (classMapping != null) {
            return String.join("", classMapping.value());
        }
        return "";
    }



    private static String getMethodPath(Method method, String basePath) {
        StringBuilder pathBuilder = new StringBuilder(basePath);


        GetMapping getMapping = AnnotationUtils.findAnnotation(method, GetMapping.class);
        if (getMapping != null) {
            return pathBuilder.append(String.join("", getMapping.value())).toString();
        }

        PostMapping postMapping = AnnotationUtils.findAnnotation(method, PostMapping.class);
        if (postMapping != null) {
            return pathBuilder.append(String.join("", postMapping.value())).toString();
        }

        PutMapping putMapping = AnnotationUtils.findAnnotation(method, PutMapping.class);
        if (putMapping != null) {
            return pathBuilder.append(String.join("", putMapping.value())).toString();
        }

        DeleteMapping deleteMapping = AnnotationUtils.findAnnotation(method, DeleteMapping.class);
        if (deleteMapping != null) {
            return pathBuilder.append(String.join("", deleteMapping.value())).toString();
        }

        RequestMapping methodMapping = AnnotationUtils.findAnnotation(method, RequestMapping.class);
        if (methodMapping != null) {
            return pathBuilder.append(String.join("", methodMapping.value())).toString();
        }

        return null; // 没有路由映射
    }

}
