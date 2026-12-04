package edu.course.minispring.bean;

import java.util.Objects;

/**
 * BeanFactory 访问统计装饰器。
 *
 * 包装原有 BeanFactory，在不修改原有 Bean 获取逻辑的前提下，
 * 统计外部 getBean 请求的总数、成功数和失败数。
 */
public final class MetricsBeanFactory implements BeanFactory {

    // 被包装的原始 BeanFactory
    private final BeanFactory delegate;

    // 总请求次数
    private long totalRequests;

    // 成功请求次数
    private long successfulRequests;

    // 失败请求次数
    private long failedRequests;

    public MetricsBeanFactory(BeanFactory delegate) {
        this.delegate = Objects.requireNonNull(
                delegate, "被包装的 BeanFactory 不能为空"
        );
    }

    /**
     * 按名称获取 Bean，并记录本次请求。
     */
    @Override
    public Object getBean(String beanName) {
        totalRequests++;

        try {
            Object bean = delegate.getBean(beanName);
            successfulRequests++;
            return bean;
        } catch (RuntimeException e) {
            failedRequests++;
            throw e;
        }
    }

    /**
     * 按类型获取 Bean，并记录本次请求。
     */
    @Override
    public <T> T getBean(Class<T> type) {
        totalRequests++;

        try {
            T bean = delegate.getBean(type);
            successfulRequests++;
            return bean;
        } catch (RuntimeException e) {
            failedRequests++;
            throw e;
        }
    }

    /**
     * 获取当前访问统计快照。
     */
    public BeanAccessStats getBeanAccessStats() {
        return new BeanAccessStats(
                totalRequests,
                successfulRequests,
                failedRequests
        );
    }
}