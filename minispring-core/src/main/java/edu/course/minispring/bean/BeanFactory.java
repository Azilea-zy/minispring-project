package edu.course.minispring.bean;

/**
 * 获取 Bean 的统一入口。
 * B 部分的统计装饰器只需实现此接口，即可在不修改容器查找逻辑的前提下增加访问统计。
 */
public interface BeanFactory {

    /**
     * 按名称获取 Bean。
     */
    Object getBean(String beanName);

    /**
     * 按类型获取 Bean；存在多个候选时抛出 {@code NoUniqueBeanException}。
     */
    <T> T getBean(Class<T> type);
}
