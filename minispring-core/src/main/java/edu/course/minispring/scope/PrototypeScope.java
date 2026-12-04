package edu.course.minispring.scope;

import java.util.function.Supplier;

/**
 * 原型作用域：每次获取都调用 creator 创建新对象，容器不缓存。
 */
public final class PrototypeScope implements Scope {

    @Override
    public Object get(String beanName, Supplier<Object> creator) {
        return creator.get();
    }

    @Override
    public boolean contains(String beanName) {
        return false;
    }

    @Override
    public void clear() {
        // 原型对象不由容器持有，无需清理
    }
}
