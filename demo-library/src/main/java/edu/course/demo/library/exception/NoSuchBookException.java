package edu.course.demo.library.exception;

/**
 * 按图书标识查找失败时抛出。
 */
public class NoSuchBookException extends RuntimeException {

    public NoSuchBookException(String message) {
        super(message);
    }
}
