package edu.course.minispring.exception;

/**
 * 容器状态不允许当前操作时抛出，例如未 start 就 getBean、start 后继续 register。
 */
public class ContainerStateException extends MiniSpringException {

    public ContainerStateException(String message) {
        super(message);
    }
}
