package edu.course.minispring.integration;

import edu.course.demo.venue.api.VenueOperations;
import edu.course.demo.venue.notice.CampusNoticeSender;
import edu.course.demo.venue.service.VenueService;
import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.aop.ProxyFactory;
import edu.course.minispring.framework.support.RecordingNoticeSender;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T14：跨模块集成——场地登记业务在真实容器中装配，代理与通知均被观测。
 */
class VenueIntegrationTest {

    @Test
    void t14_venueBusinessWiredWithProxyAndRecordingNotice() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.setBeanPostProcessor(new ProxyFactory());
            context.register("venueService", VenueService.class);
            context.register("emailNotice", RecordingNoticeSender.class);
            context.register("campusNotice", CampusNoticeSender.class);
            context.start();

            VenueOperations venue = context.getBean(VenueOperations.class);

            assertTrue(Proxy.isProxyClass(venue.getClass()), "代理轨迹应生效");

            String receipt = venue.reserve("A101", "礼堂", "张三");
            assertEquals("场地已登记:A101:礼堂", receipt);
            assertEquals(1, venue.getRegisteredCount());

            RecordingNoticeSender sender = context.getBean(RecordingNoticeSender.class);
            assertEquals(1, sender.count());
            assertEquals(List.of("张三"), sender.recipients());
            assertEquals(List.of("场地已登记:A101:礼堂"), sender.contents());
        }
    }
}
