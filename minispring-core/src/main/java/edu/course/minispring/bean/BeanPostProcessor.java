package edu.course.minispring.bean;

/**
 * Bean 创建完成、初始化方法执行之后的后处理钩子。
 * B 部分通过它把目标对象包装成 JDK 动态代理；A 部分保证这是唯一的代理接入点。
 */
@FunctionalInterface
public interface BeanPostProcessor {

    /**
     * 默认实现：原样返回，不改变 Bean。
     */
    BeanPostProcessor IDENTITY = (beanName, bean, beanClass) -> bean;

    /**
     * @param beanName  Bean 名称
     * @param bean      已完成构造器注入与 @Init 的原始对象
     * @param beanClass 注册的实现类
     * @return 对外暴露的对象；不得返回 null
     */
    Object postProcess(String beanName, Object bean, Class<?> beanClass);
}
