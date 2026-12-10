package edu.course.minispring.framework.support;

import edu.course.demo.venue.notice.NoticeSender;

import java.util.ArrayList;
import java.util.List;

/**
 * 测试替身：记录每次通知的接收者与内容，供集成测试观察。
 * 有且仅有一个 public 无参构造器，以便作为 Bean 注册。
 */
public class RecordingNoticeSender implements NoticeSender {

    private final List<String> recipients = new ArrayList<>();
    private final List<String> contents = new ArrayList<>();

    @Override
    public void send(String recipient, String content) {
        recipients.add(recipient);
        contents.add(content);
    }

    public int count() {
        return recipients.size();
    }

    public List<String> recipients() {
        return recipients;
    }

    public List<String> contents() {
        return contents;
    }
}
