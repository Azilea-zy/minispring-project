package edu.course.demo.venue.service;

import edu.course.demo.venue.api.VenueOperations;
import edu.course.demo.venue.notice.NoticeSender;
import edu.course.demo.venue.store.VenueStore;
import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.annotation.Qualifier;

/**
 * 场地登记服务：保存登记记录、生成回执、发送通知。
 */
public class VenueService implements VenueOperations {

    private final NoticeSender noticeSender;
    private final VenueStore store = new VenueStore();

    public VenueService(@Qualifier("emailNotice") NoticeSender noticeSender) {
        this.noticeSender = noticeSender;
    }

    @Override
    @Monitored
    public String reserve(String activityId, String room, String leader) {
        String record = activityId + ":" + room;
        store.add(record);
        String receipt = "场地已登记:" + record;
        noticeSender.send(leader, receipt);
        return receipt;
    }

    @Override
    public int getRegisteredCount() {
        return store.count();
    }
}
