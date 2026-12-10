package edu.course.demo.library.notice;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

//模拟邮件通知：只记录发送内容供测试断言，不做真实发送。
public final class MockEmailNoticeSender implements NoticeSender {

    public record SentNotice(String recipient, String message) {
    }

    private final List<SentNotice> sent = new ArrayList<>();

    @Override
    public void send(String recipient, String message) {
        sent.add(new SentNotice(
                Objects.requireNonNull(recipient, "recipient 不能为空"),
                Objects.requireNonNull(message, "message 不能为空")
        ));
    }

    public List<SentNotice> sentNotices() {
        return List.copyOf(sent);
    }

    public int sentCount() {
        return sent.size();
    }
}
