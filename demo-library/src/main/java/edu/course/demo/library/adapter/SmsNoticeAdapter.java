package edu.course.demo.library.adapter;

import edu.course.demo.library.exception.NoticeDeliveryException;
import edu.course.demo.library.notice.NoticeSender;
import edu.course.demo.library.thirdparty.LegacySmsClient;

import java.util.Objects;

// 短信适配器,把不兼容的第三方 LegacySmsClient 适配成 NoticeSender。
public final class SmsNoticeAdapter implements NoticeSender {

    private final LegacySmsClient legacySmsClient;

    public SmsNoticeAdapter(LegacySmsClient legacySmsClient) {
        this.legacySmsClient = Objects.requireNonNull(legacySmsClient, "legacySmsClient 不能为空");
    }

    @Override
    public void send(String recipient, String message) {
        boolean delivered = legacySmsClient.pushText(recipient, message);
        if (!delivered) {
            throw new NoticeDeliveryException(
                    "短信网关发送失败: recipient=" + recipient + ", message=" + message);
        }
    }
}
