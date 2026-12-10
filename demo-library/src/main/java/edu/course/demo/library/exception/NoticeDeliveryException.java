package edu.course.demo.library.exception;

/**
 * 通知渠道发送失败时抛出，例如第三方短信网关返回 false。
 */
public class NoticeDeliveryException extends RuntimeException {

    public NoticeDeliveryException(String message) {
        super(message);
    }
}
