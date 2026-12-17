package edu.course.minispring;

import edu.course.minispring.bean.BeanAccessStats;
import edu.course.minispring.bean.BeanDefinitionRegistry;
import edu.course.minispring.bean.BeanPostProcessor;
import edu.course.minispring.bean.DefaultBeanFactory;
import edu.course.minispring.bean.MetricsBeanFactory;
import edu.course.minispring.exception.ContainerStateException;
import edu.course.minispring.scope.ScopeType;

import java.util.Objects;

/**
 * 容器外观：对用户暴露 register / start / getBean / close，内部协调注册表、
 * 工厂、作用域与生命周期。状态机保证非法时序被立即拒绝。
 */
public final class MiniApplicationContext implements AutoCloseable {

    private final BeanDefinitionRegistry registry = new BeanDefinitionRegistry();
    private final DefaultBeanFactory beanFactory = new DefaultBeanFactory(registry);

    /**
     * 对外 getBean 统一经过统计装饰器；内部依赖解析仍由 beanFactory 自己完成，不重复计数。
     */
    private final MetricsBeanFactory metricsBeanFactory = new MetricsBeanFactory(beanFactory);

    private ContainerState state = ContainerState.NEW;

    public void register(String beanName, Class<?> beanClass) {
        register(beanName, beanClass, ScopeType.SINGLETON);
    }

    public void register(String beanName, Class<?> beanClass, ScopeType scopeType) {
        requireState(ContainerState.NEW, "注册 Bean");
        registry.register(beanName, beanClass, scopeType);
    }

    /**
     * NEW -> RUNNING；重复 start 为空操作；CLOSED 之后不可再启动。
     */
    public void start() {
        if (state == ContainerState.CLOSED) {
            throw new ContainerStateException("容器已关闭，不能再次启动");
        }
        if (state == ContainerState.RUNNING) {
            return;
        }
        state = ContainerState.RUNNING;
    }

    public Object getBean(String beanName) {
        requireState(ContainerState.RUNNING, "获取 Bean");
        return metricsBeanFactory.getBean(beanName);
    }

    public <T> T getBean(Class<T> type) {
        requireState(ContainerState.RUNNING, "获取 Bean");
        return metricsBeanFactory.getBean(type);
    }

    /**
     * 返回对外 getBean 请求的只读统计快照，总共多少次、成功多少、失败多少。读取快照本身不计数，任意状态下均可读取。
     */
    public BeanAccessStats getBeanAccessStats() {
        return metricsBeanFactory.getBeanAccessStats();
    }

    /**
     * 供 B 部分安装代理后处理器；只允许在 NEW 状态调用。
     */
    public void setBeanPostProcessor(BeanPostProcessor beanPostProcessor) {
        requireState(ContainerState.NEW, "安装 BeanPostProcessor");
        beanFactory.setBeanPostProcessor(Objects.requireNonNull(beanPostProcessor,
                "BeanPostProcessor 不能为空"));
    }

    public ContainerState getState() {
        return state;
    }

    /**
     * 幂等关闭：销毁所有已初始化的 singleton，清理缓存并进入 CLOSED。
     */
    @Override
    public void close() {
        if (state == ContainerState.CLOSED) {
            return;
        }
        state = ContainerState.CLOSED;
        try {
            beanFactory.destroy();
        } finally {
            registry.clear();
        }
    }

    private void requireState(ContainerState expected, String action) {
        if (state != expected) {
            throw new ContainerStateException("容器当前状态为 " + state + "，不能" + action);
        }
    }
}
