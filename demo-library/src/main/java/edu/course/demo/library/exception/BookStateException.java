package edu.course.demo.library.exception;

/**
 * 图书状态不允许当前操作时抛出（借非 AVAILABLE、还非 BORROWED）。
 */
public class BookStateException extends RuntimeException {

    public BookStateException(String message) {
        super(message);
    }
}
