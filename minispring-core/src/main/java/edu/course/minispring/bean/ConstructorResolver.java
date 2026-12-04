package edu.course.minispring.bean;

import edu.course.minispring.annotation.Qualifier;
import edu.course.minispring.exception.BeanCreationException;
import edu.course.minispring.exception.BeanDefinitionException;
import edu.course.minispring.exception.NoSuchBeanException;

import java.lang.reflect.Constructor;
import java.lang.reflect.Parameter;

/**
 * 构造器解析与参数解析。
 * 规则：每个 Bean 必须有且只有一个 public 构造器；参数按类型注入，
 * 多候选时用 {@link Qualifier} 按名称消除歧义。
 */
public final class ConstructorResolver {

    public Constructor<?> resolveConstructor(Class<?> beanClass) {
        Constructor<?>[] constructors = beanClass.getConstructors();
        if (constructors.length != 1) {
            throw new BeanDefinitionException("Bean 类 " + beanClass.getName()
                    + " 必须且只能声明一个 public 构造器，实际找到 " + constructors.length + " 个");
        }
        return constructors[0];
    }

    public Object[] resolveArguments(Constructor<?> constructor, BeanFactory beanFactory) {
        Parameter[] parameters = constructor.getParameters();
        Object[] arguments = new Object[parameters.length];

        for (int i = 0; i < parameters.length; i++) {
            Parameter parameter = parameters[i];
            Class<?> parameterType = parameter.getType();

            if (parameterType.isPrimitive()) {
                throw new BeanDefinitionException("不支持值类型构造器参数: "
                        + constructor.getDeclaringClass().getName() + " 的第 " + (i + 1)
                        + " 个参数 (" + parameterType.getName() + ")");
            }

            Qualifier qualifier = parameter.getAnnotation(Qualifier.class);
            Object value;
            if (qualifier != null) {
                value = resolveByQualifier(qualifier, parameterType, beanFactory, constructor, i);
            } else {
                value = beanFactory.getBean(parameterType);
            }

            if (value == null) {
                throw new BeanCreationException("构造器参数注入为 null: "
                        + constructor.getDeclaringClass().getName() + " 的第 " + (i + 1)
                        + " 个参数 (" + parameterType.getName() + ")");
            }
            arguments[i] = value;
        }
        return arguments;
    }

    private Object resolveByQualifier(Qualifier qualifier, Class<?> parameterType,
                                      BeanFactory beanFactory, Constructor<?> constructor, int index) {
        String beanName = qualifier.value();
        if (beanName.isBlank()) {
            throw new BeanDefinitionException("@Qualifier 不能为空，位置: "
                    + constructor.getDeclaringClass().getName() + " 的第 " + (index + 1) + " 个参数");
        }

        Object value;
        try {
            value = beanFactory.getBean(beanName);
        } catch (NoSuchBeanException e) {
            throw new NoSuchBeanException("@Qualifier(\"" + beanName + "\") 指定的 Bean 不存在，位置: "
                    + constructor.getDeclaringClass().getName() + " 的第 " + (index + 1) + " 个参数");
        }

        if (!parameterType.isInstance(value)) {
            throw new BeanDefinitionException("@Qualifier(\"" + beanName + "\") 的 Bean 类型 "
                    + value.getClass().getName() + " 与参数类型 " + parameterType.getName() + " 不兼容");
        }
        return value;
    }
}
