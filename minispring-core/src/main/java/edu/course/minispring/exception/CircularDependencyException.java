package edu.course.minispring.exception;

/**
 * 构造器依赖出现环时抛出，异常消息包含完整的依赖路径，例如 A -> B -> A。
 */
public class CircularDependencyException extends BeanCreationException {

    public CircularDependencyException(String message) {
        super(message);
    }
}
