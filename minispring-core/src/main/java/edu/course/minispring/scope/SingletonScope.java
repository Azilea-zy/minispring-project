package edu.course.minispring.scope;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 单例作用域：同名的 Bean 只创建一次，之后返回缓存对象。
 */
public final class SingletonScope implements Scope {

    private final Map<String, Object> objects = new LinkedHashMap<>();

    @Override
    public Object get(String beanName, Supplier<Object> creator) {
        if (objects.containsKey(beanName)) {
            return objects.get(beanName);
        }
        Object created = creator.get();
        objects.put(beanName, created);
        return created;
    }

    @Override
    public boolean contains(String beanName) {
        return objects.containsKey(beanName);
    }

    @Override
    public void clear() {
        objects.clear();
    }
}
