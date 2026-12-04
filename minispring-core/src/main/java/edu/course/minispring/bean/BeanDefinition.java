package edu.course.minispring.bean;

import edu.course.minispring.exception.BeanDefinitionException;
import edu.course.minispring.scope.ScopeType;

import java.util.Objects;

/**
 * 一个 Bean 的注册信息：名称、实现类、作用域。
 * 注册之后不可修改。
 */
public final class BeanDefinition {

    private final String name;
    private final Class<?> beanClass;
    private final ScopeType scopeType;

    public BeanDefinition(String name, Class<?> beanClass, ScopeType scopeType) {
        if (name == null || name.isBlank()) {
            throw new BeanDefinitionException("Bean 名称不能为空");
        }
        this.name = name;
        this.beanClass = Objects.requireNonNull(beanClass, "Bean 实现类不能为空: " + name);
        this.scopeType = Objects.requireNonNull(scopeType, "Bean 作用域不能为空: " + name);
    }

    public String getName() {
        return name;
    }

    public Class<?> getBeanClass() {
        return beanClass;
    }

    public ScopeType getScopeType() {
        return scopeType;
    }

    @Override
    public String toString() {
        return "BeanDefinition{name='" + name + "', beanClass=" + beanClass.getName()
                + ", scopeType=" + scopeType + '}';
    }
}
