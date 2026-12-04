package edu.course.minispring.scope;

import java.util.function.Supplier;

/**
 * 作用域策略。A 部分用该接口体现“策略模式”：
 * 容器的创建流程不变，只替换缓存策略。
 */
public interface Scope {

    /**
     * 获取 Bean；不存在时调用 creator 创建。
     */
    Object get(String beanName, Supplier<Object> creator);

    boolean contains(String beanName);

    void clear();
}
