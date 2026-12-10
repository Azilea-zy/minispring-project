package edu.course.demo.venue.demo;

import edu.course.demo.venue.api.VenueOperations;
import edu.course.demo.venue.notice.CampusNoticeSender;
import edu.course.demo.venue.notice.EmailNoticeSender;
import edu.course.demo.venue.service.VenueService;
import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.aop.ProxyFactory;

/**
 * 场地登记示例入口。
 */
public final class VenueDemoMain {

    private VenueDemoMain() {
    }

    public static void main(String[] args) {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.setBeanPostProcessor(new ProxyFactory());
            context.register("venueService", VenueService.class);
            context.register("emailNotice", EmailNoticeSender.class);
            context.register("campusNotice", CampusNoticeSender.class);
            context.start();

            VenueOperations venue = context.getBean(VenueOperations.class);
            String receipt = venue.reserve("A101", "礼堂", "张三");
            System.out.println("回执: " + receipt);

            VenueOperations again = context.getBean(VenueOperations.class);
            System.out.println("两次获取是同一实例: " + (venue == again));

            System.out.println("已登记数量: " + venue.getRegisteredCount());
        }
    }
}
