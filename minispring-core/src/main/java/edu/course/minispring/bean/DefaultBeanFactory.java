package edu.course.minispring.bean;

import edu.course.minispring.exception.BeanCreationException;
import edu.course.minispring.exception.BeanDefinitionException;
import edu.course.minispring.exception.MiniSpringException;
import edu.course.minispring.exception.NoSuchBeanException;
import edu.course.minispring.exception.NoUniqueBeanException;
import edu.course.minispring.lifecycle.LifecycleManager;
import edu.course.minispring.scope.PrototypeScope;
import edu.course.minispring.scope.Scope;
import edu.course.minispring.scope.ScopeType;
import edu.course.minispring.scope.SingletonScope;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 默认 Bean 工厂：完成构造器注入、作用域缓存、生命周期与循环依赖检测。
 * 代理只通过 {@link BeanPostProcessor} 接入，B 部分无需修改查找与创建逻辑。
 */
public final class DefaultBeanFactory implements BeanFactory {

    private final BeanDefinitionRegistry registry;
    private final Map<ScopeType, Scope> scopes = new EnumMap<>(ScopeType.class);
    private final Map<String, Object> singletonTargets = new LinkedHashMap<>();
    private final CreationContext creationContext = new CreationContext();
    private final ConstructorResolver constructorResolver = new ConstructorResolver();
    private final LifecycleManager lifecycleManager = new LifecycleManager();

    private BeanPostProcessor beanPostProcessor = BeanPostProcessor.IDENTITY;

    public DefaultBeanFactory(BeanDefinitionRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "BeanDefinitionRegistry 不能为空");
        scopes.put(ScopeType.SINGLETON, new SingletonScope());
        scopes.put(ScopeType.PROTOTYPE, new PrototypeScope());
    }

    @Override
    public Object getBean(String beanName) {
        BeanDefinition definition = registry.getBeanDefinition(beanName);
        Scope scope = scopes.get(definition.getScopeType());
        return scope.get(beanName, () -> createBean(definition));
    }

    @Override
    public <T> T getBean(Class<T> type) {
        Objects.requireNonNull(type, "Bean 类型不能为空");

        List<String> candidates = new ArrayList<>();
        for (String beanName : registry.getBeanDefinitionNames()) {
            BeanDefinition definition = registry.getBeanDefinition(beanName);
            if (type.isAssignableFrom(definition.getBeanClass())) {
                candidates.add(beanName);
            }
        }

        if (candidates.isEmpty()) {
            throw new NoSuchBeanException("未找到类型为 " + type.getName() + " 的 Bean");
        }
        if (candidates.size() > 1) {
            throw new NoUniqueBeanException("类型 " + type.getName() + " 存在多个候选 Bean: "
                    + String.join(", ", candidates) + "；请在构造器参数上使用 @Qualifier");
        }

        String beanName = candidates.get(0);
        Object bean = getBean(beanName);
        if (!type.isInstance(bean)) {
            throw new BeanDefinitionException("Bean '" + beanName + "' 对外暴露的类型是 "
                    + bean.getClass().getName() + "，不能按 " + type.getName()
                    + " 获取；请使用其实现的接口类型");
        }
        return type.cast(bean);
    }

    public boolean containsBean(String beanName) {
        return registry.containsBeanDefinition(beanName);
    }

    /**
     * 由 A 的 Context 在 NEW 状态安装；B 用它挂载代理后处理。
     */
    public void setBeanPostProcessor(BeanPostProcessor beanPostProcessor) {
        this.beanPostProcessor = Objects.requireNonNull(beanPostProcessor, "BeanPostProcessor 不能为空");
    }

    public void destroy() {
        lifecycleManager.destroyAll();
        singletonTargets.clear();
        for (Scope scope : scopes.values()) {
            scope.clear();
        }
        creationContext.reset();
    }

    private Object createBean(BeanDefinition definition) {
        String beanName = definition.getName();
        creationContext.enter(beanName);
        try {
            Class<?> beanClass = definition.getBeanClass();
            Constructor<?> constructor = constructorResolver.resolveConstructor(beanClass);
            Object[] arguments = constructorResolver.resolveArguments(constructor, this);
            Object target = constructor.newInstance(arguments);

            lifecycleManager.invokeInit(beanName, target);

            Object exposed = beanPostProcessor.postProcess(beanName, target, beanClass);
            if (exposed == null) {
                throw new BeanCreationException("BeanPostProcessor 返回了 null: " + beanName);
            }

            if (definition.getScopeType() == ScopeType.SINGLETON) {
                singletonTargets.put(beanName, target);
                lifecycleManager.registerForDestruction(beanName, target);
            }
            return exposed;
        } catch (MiniSpringException e) {
            throw e;
        } catch (InvocationTargetException e) {
            throw new BeanCreationException("Bean 构造失败: " + beanName, e.getTargetException());
        } catch (ReflectiveOperationException e) {
            throw new BeanCreationException("Bean 创建失败: " + beanName, e);
        } finally {
            creationContext.exit();
        }
    }
}
