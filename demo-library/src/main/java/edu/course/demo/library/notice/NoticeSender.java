package edu.course.demo.library.notice;

/**
 * 通知发送接口：借阅通知与场地登记各自定义，互不依赖框架或第三方。
 */
public interface NoticeSender {

    /**
     * @param recipient 接收者（邮件地址或短信号码的模拟值）
     * @param message   通知内容
     * @throws edu.course.demo.library.exception.NoticeDeliveryException 渠道发送失败
     */
    void send(String recipient, String message);
}
