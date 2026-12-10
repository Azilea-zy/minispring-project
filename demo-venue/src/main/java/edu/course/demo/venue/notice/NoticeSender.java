package edu.course.demo.venue.notice;

/**
 * 通知发送接口。
 */
public interface NoticeSender {

    void send(String recipient, String content);
}
