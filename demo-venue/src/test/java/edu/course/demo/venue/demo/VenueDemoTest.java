package edu.course.demo.venue.demo;

import edu.course.demo.venue.api.VenueOperations;
import edu.course.demo.venue.notice.CampusNoticeSender;
import edu.course.demo.venue.notice.EmailNoticeSender;
import edu.course.demo.venue.service.VenueService;
import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.aop.ProxyFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * V02：用真实容器装配 VenueService 与两个通知实现，验证代理语义与单例。
 */
class VenueDemoTest {

    @Test
    void containerWiresVenueServiceAndReturnsSameInstance() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.setBeanPostProcessor(new ProxyFactory());
            context.register("venueService", VenueService.class);
            context.register("emailNotice", EmailNoticeSender.class);
            context.register("campusNotice", CampusNoticeSender.class);
            context.start();

            VenueOperations first = context.getBean(VenueOperations.class);
            VenueOperations second = context.getBean(VenueOperations.class);

            assertSame(first, second, "单例 Bean 两次获取应返回同一实例");

            String receipt = first.reserve("A101", "礼堂", "张三");
            assertEquals("场地已登记:A101:礼堂", receipt);
            assertEquals(1, first.getRegisteredCount());
        }
    }
}
