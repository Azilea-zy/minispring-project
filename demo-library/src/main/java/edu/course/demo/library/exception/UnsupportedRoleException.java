package edu.course.demo.library.exception;

/**
 * 借阅者身份没有对应借阅策略时抛出。
 */
public class UnsupportedRoleException extends RuntimeException {

    public UnsupportedRoleException(String message) {
        super(message);
    }
}
