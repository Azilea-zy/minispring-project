package edu.course.minispring.lifecycle;

import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Init;
import edu.course.minispring.exception.BeanCreationException;
import edu.course.minispring.exception.BeanDefinitionException;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 生命周期管理：
 * 1. 注入完成后调用一次 @Init；
 * 2. 只登记成功初始化的 singleton；
 * 3. close 时按初始化完成顺序的逆序调用 @Destroy；
 * 4. 单个销毁异常不影响其余 Bean。
 */
public final class LifecycleManager {

    private final Map<String, Object> initializedSingletons = new LinkedHashMap<>();

    public void invokeInit(String beanName, Object bean) {
        for (Method method : findLifecycleMethods(bean.getClass(), Init.class)) {
            if (method.getParameterCount() != 0) {
                throw new BeanDefinitionException("@Init 方法不能带有参数: "
                        + bean.getClass().getName() + "." + method.getName());
            }
            try {
                method.setAccessible(true);
                method.invoke(bean);
            } catch (InvocationTargetException e) {
                throw new BeanCreationException("@Init 方法执行失败: " + beanName + "."
                        + method.getName(), e.getTargetException());
            } catch (ReflectiveOperationException e) {
                throw new BeanCreationException("无法调用 @Init 方法: " + beanName + "."
                        + method.getName(), e);
            }
        }
    }

    public void registerForDestruction(String beanName, Object bean) {
        initializedSingletons.put(beanName, bean);
    }

    public void destroyAll() {
        List<String> names = new ArrayList<>(initializedSingletons.keySet());
        Collections.reverse(names);
        List<String> failures = new ArrayList<>();
        for (String beanName : names) {
            Object bean = initializedSingletons.get(beanName);
            for (Method method : findLifecycleMethods(bean.getClass(), Destroy.class)) {
                try {
                    method.setAccessible(true);
                    method.invoke(bean);
                } catch (Exception e) {
                    Throwable cause = e instanceof InvocationTargetException ite && ite.getTargetException() != null
                            ? ite.getTargetException() : e;
                    failures.add(beanName + "." + method.getName() + " -> " + cause);
                }
            }
        }
        initializedSingletons.clear();
        if (!failures.isEmpty()) {
            System.err.println("[MiniSpring] @Destroy 执行失败 " + failures.size()
                    + " 处，已继续销毁其余 Bean: " + String.join("; ", failures));
        }
    }

    private List<Method> findLifecycleMethods(Class<?> beanClass,
                                              Class<? extends Annotation> annotation) {
        List<Method> methods = new ArrayList<>();
        for (Class<?> current = beanClass; current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (!method.isSynthetic() && method.isAnnotationPresent(annotation)) {
                    methods.add(method);
                }
            }
        }
        return methods;
    }
}
