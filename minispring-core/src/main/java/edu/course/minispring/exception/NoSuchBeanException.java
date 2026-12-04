package edu.course.minispring.exception;

/**
 * 按名称或类型找不到 Bean 时抛出。
 */
public class NoSuchBeanException extends MiniSpringException {

    public NoSuchBeanException(String message) {
        super(message);
    }
}
