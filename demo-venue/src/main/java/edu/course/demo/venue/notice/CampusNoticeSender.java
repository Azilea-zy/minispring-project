package edu.course.demo.venue.notice;

/**
 * 校园通知实现：仅打印到控制台，不真正发送短信。
 */
public class CampusNoticeSender implements NoticeSender {

    @Override
    public void send(String recipient, String content) {
        System.out.println("[校园通知] 接收者: " + recipient + "，内容: " + content);
    }
}
