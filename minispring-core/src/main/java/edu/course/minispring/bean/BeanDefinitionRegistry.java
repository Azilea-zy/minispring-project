package edu.course.minispring.bean;

import edu.course.minispring.exception.BeanDefinitionException;
import edu.course.minispring.exception.NoSuchBeanException;
import edu.course.minispring.scope.ScopeType;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Bean 定义注册表。只保存“怎么创建”，不保存 Bean 实例。
 * 注册顺序被保留，便于稳定地报错与销毁。
 */
public final class BeanDefinitionRegistry {

    private final Map<String, BeanDefinition> definitions = new LinkedHashMap<>();

    public void register(String beanName, Class<?> beanClass) {
        register(beanName, beanClass, ScopeType.SINGLETON);
    }

    public void register(String beanName, Class<?> beanClass, ScopeType scopeType) {
        if (definitions.containsKey(beanName)) {
            throw new BeanDefinitionException("Bean 名称重复注册: " + beanName);
        }
        definitions.put(beanName, new BeanDefinition(beanName, beanClass, scopeType));
    }

    public BeanDefinition getBeanDefinition(String beanName) {
        BeanDefinition definition = definitions.get(beanName);
        if (definition == null) {
            throw new NoSuchBeanException("未找到 Bean: " + beanName);
        }
        return definition;
    }

    public boolean containsBeanDefinition(String beanName) {
        return definitions.containsKey(beanName);
    }

    public Collection<String> getBeanDefinitionNames() {
        return Collections.unmodifiableCollection(definitions.keySet());
    }

    public void clear() {
        definitions.clear();
    }
}
