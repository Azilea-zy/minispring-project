package edu.course.minispring.scope;

/**
 * Bean 的作用域类型。
 */
public enum ScopeType {
    /** 整个容器内共享同一个实例。 */
    SINGLETON,
    /** 每次获取都创建新实例。 */
    PROTOTYPE
}
