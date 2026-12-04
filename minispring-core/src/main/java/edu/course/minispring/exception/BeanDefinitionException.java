package edu.course.minispring.exception;

/**
 * Bean 定义不合法时抛出，例如名称重复、类为空、构造器数量不符合要求。
 */
public class BeanDefinitionException extends MiniSpringException {

    public BeanDefinitionException(String message) {
        super(message);
    }

    public BeanDefinitionException(String message, Throwable cause) {
        super(message, cause);
    }
}
