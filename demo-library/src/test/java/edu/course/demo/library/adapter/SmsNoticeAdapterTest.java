package edu.course.demo.library.adapter;

import edu.course.demo.library.exception.NoticeDeliveryException;
import edu.course.demo.library.thirdparty.LegacySmsClient;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

//适配器把 pushText 调用与 true/false 结果正确映射。
 //LegacySmsClient 是 final 类，用 Mockito 的 inline mock maker 模拟 false 分支。
 
class SmsNoticeAdapterTest {

    @Test
    void l07_realGatewaySuccessCallsPushTextOnce() {
        LegacySmsClient client = new LegacySmsClient();
        SmsNoticeAdapter adapter = new SmsNoticeAdapter(client);

        assertDoesNotThrow(() -> adapter.send("13800000001", "借阅成功:B-001:借期14天"));

        assertEquals(1, client.pushedCount());
    }

    @Test
    void t17_mockedGatewaySuccessForwardsRecipientAndMessage() {
        LegacySmsClient client = mock(LegacySmsClient.class);
        when(client.pushText("13800000001", "借阅成功:B-001:借期14天")).thenReturn(true);
        SmsNoticeAdapter adapter = new SmsNoticeAdapter(client);

        adapter.send("13800000001", "借阅成功:B-001:借期14天");

        verify(client).pushText("13800000001", "借阅成功:B-001:借期14天");
    }

    @Test
    void l08_gatewayFalseMapsToRecognizableException() {
        LegacySmsClient client = mock(LegacySmsClient.class);
        when(client.pushText("13800000002", "任意内容")).thenReturn(false);
        SmsNoticeAdapter adapter = new SmsNoticeAdapter(client);

        NoticeDeliveryException exception = assertThrows(NoticeDeliveryException.class,
                () -> adapter.send("13800000002", "任意内容"));

        assertTrue(exception.getMessage().contains("发送失败"));
        assertTrue(exception.getMessage().contains("13800000002"));
    }

    @Test
    void adapterRejectsNullClient() {
        assertThrows(NullPointerException.class, () -> new SmsNoticeAdapter(null));
    }
}
