package edu.course.demo.venue.service;

import edu.course.demo.venue.notice.NoticeSender;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * V01：VenueService 的纯单元测试，用本地假 NoticeSender 观察通知。
 */
class VenueServiceTest {

    private static final class RecordingNotice implements NoticeSender {

        final List<String> recipients = new ArrayList<>();
        final List<String> contents = new ArrayList<>();

        @Override
        public void send(String recipient, String content) {
            recipients.add(recipient);
            contents.add(content);
        }
    }

    @Test
    void reserveReturnsReceiptAndSendsNotice() {
        RecordingNotice notice = new RecordingNotice();
        VenueService service = new VenueService(notice);

        String receipt = service.reserve("A101", "礼堂", "张三");

        assertEquals("场地已登记:A101:礼堂", receipt);
        assertEquals(1, service.getRegisteredCount());
        assertEquals(List.of("张三"), notice.recipients);
        assertEquals(List.of("场地已登记:A101:礼堂"), notice.contents);
    }
}
