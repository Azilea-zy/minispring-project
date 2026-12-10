package edu.course.demo.venue.notice;

/**
 * 邮件通知实现：仅打印到控制台，不真正发送邮件。
 */
public class EmailNoticeSender implements NoticeSender {

    @Override
    public void send(String recipient, String content) {
        System.out.println("[邮件通知] 接收者: " + recipient + "，内容: " + content);
    }
}
