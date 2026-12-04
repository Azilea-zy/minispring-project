package edu.course.minispring.exception;

/**
 * MiniSpring 所有受控异常的基类。
 */
public class MiniSpringException extends RuntimeException {

    public MiniSpringException(String message) {
        super(message);
    }

    public MiniSpringException(String message, Throwable cause) {
        super(message, cause);
    }
}
