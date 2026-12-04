package edu.course.minispring;

/**
 * 容器生命周期状态。
 * NEW：只允许注册 Bean；RUNNING：只允许获取 Bean；CLOSED：不可再获取。
 */
public enum ContainerState {
    NEW,
    RUNNING,
    CLOSED
}
