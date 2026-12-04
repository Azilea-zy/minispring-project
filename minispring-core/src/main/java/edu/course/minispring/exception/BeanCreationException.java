package edu.course.minispring.exception;

/**
 * Bean 实例化、初始化或后处理失败时抛出。
 */
public class BeanCreationException extends MiniSpringException {

    public BeanCreationException(String message) {
        super(message);
    }

    public BeanCreationException(String message, Throwable cause) {
        super(message, cause);
    }
}
