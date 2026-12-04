
package edu.course.minispring.aop;

import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.bean.BeanPostProcessor;
import edu.course.minispring.exception.BeanDefinitionException;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * JDK 动态代理工厂。
 *
 * 实现 BeanPostProcessor，在 Bean 创建完成后检查
 * 是否存在 @Monitored 标记的方法。
 *
 * 如果存在，则创建 JDK 动态代理，
 * 为目标方法增加日志和耗时统计功能。
 */
public class ProxyFactory implements BeanPostProcessor {

    // 统一使用日志拦截器和耗时统计拦截器
    private final List<MethodInterceptor> interceptors = List.of(
            new LogInterceptor(),
            new TimeInterceptor()
    );

    /**
     * Bean 创建后的处理入口。
     *
     * @param beanName Bean 名称
     * @param bean 原始 Bean 对象
     * @param beanClass Bean 注册时的实现类
     * @return 原始 Bean 或 JDK 动态代理对象
     */
    @Override
    public Object postProcess(String beanName, Object bean, Class<?> beanClass) {

        // 检查是否存在非 public 的 @Monitored 方法
        for (Method method : beanClass.getDeclaredMethods()) {
            if (method.isAnnotationPresent(Monitored.class)
                    && !Modifier.isPublic(method.getModifiers())) {
                throw new BeanDefinitionException(
                        "Bean '" + beanName + "' 的 @Monitored 方法必须是 public: "
                                + method.getName()
                );
            }
        }

        // 没有需要监控的方法，直接返回原始 Bean
        boolean hasMonitoredMethod = false;

        for (Method method : beanClass.getMethods()) {
            if (isMonitored(beanClass, method)) {
                hasMonitoredMethod = true;
                break;
            }
        }

        if (!hasMonitoredMethod) {
            return bean;
        }

        // JDK 动态代理要求目标类至少实现一个接口
        Set<Class<?>> interfaces = collectInterfaces(beanClass);

        if (interfaces.isEmpty()) {
            throw new BeanDefinitionException(
                    "Bean '" + beanName
                            + "' 存在 @Monitored 方法，但没有实现任何接口，"
                            + "无法使用 JDK 动态代理"
            );
        }

        // 创建 JDK 动态代理
        return Proxy.newProxyInstance(
                beanClass.getClassLoader(),
                interfaces.toArray(new Class<?>[0]),
                createInvocationHandler(bean, beanClass)
        );
    }

    /**
     * 创建动态代理的调用处理器。
     */
    private InvocationHandler createInvocationHandler(
            Object target, Class<?> beanClass) {

        return (proxy, method, args) -> {

            // 找到目标类中真正需要执行的方法
            Method targetMethod = beanClass.getMethod(
                    method.getName(),
                    method.getParameterTypes()
            );

            // 只拦截标记了 @Monitored 的方法
            if (isMonitored(beanClass, targetMethod)) {

                MethodInvocation invocation = new MethodInvocation(
                        target,
                        targetMethod,
                        args,
                        interceptors
                );

                return invocation.proceed();
            }

            // 未标记的方法直接调用原始对象
            return invokeTarget(target, targetMethod, args);
        };
    }

    /**
     * 判断目标方法是否标记了 @Monitored。
     * 同时支持注解写在实现类方法或接口方法上。
     */
    private boolean isMonitored(Class<?> beanClass, Method method) {

        if (method.isAnnotationPresent(Monitored.class)) {
            return true;
        }

        try {
            Method implementationMethod = beanClass.getMethod(
                    method.getName(),
                    method.getParameterTypes()
            );

            if (implementationMethod.isAnnotationPresent(Monitored.class)) {
                return true;
            }
        } catch (NoSuchMethodException e) {
            return false;
        }

        // 检查接口方法上是否存在 @Monitored
        for (Class<?> interfaceClass : collectInterfaces(beanClass)) {
            try {
                Method interfaceMethod = interfaceClass.getMethod(
                        method.getName(),
                        method.getParameterTypes()
                );

                if (interfaceMethod.isAnnotationPresent(Monitored.class)) {
                    return true;
                }
            } catch (NoSuchMethodException ignored) {
                // 当前接口没有该方法，继续检查其他接口
            }
        }

        return false;
    }

    /**
     * 收集目标类及其父类实现的所有接口。
     */
    private Set<Class<?>> collectInterfaces(Class<?> beanClass) {

        Set<Class<?>> interfaces = new LinkedHashSet<>();

        Class<?> current = beanClass;

        while (current != null) {
            for (Class<?> interfaceClass : current.getInterfaces()) {
                collectInterface(interfaceClass, interfaces);
            }

            current = current.getSuperclass();
        }

        return interfaces;
    }

    /**
     * 递归收集接口及其父接口。
     */
    private void collectInterface(
            Class<?> interfaceClass, Set<Class<?>> interfaces) {

        if (interfaces.add(interfaceClass)) {
            for (Class<?> parent : interfaceClass.getInterfaces()) {
                collectInterface(parent, interfaces);
            }
        }
    }

    /**
     * 通过反射调用真正的目标对象方法。
     */
    private Object invokeTarget(
            Object target, Method method, Object[] args) throws Throwable {

        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }
}
