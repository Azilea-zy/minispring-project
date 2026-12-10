package edu.course.demo.library.event;

import java.util.ArrayList;
import java.util.List;

// 审计监听器，记录每一次借阅成功事件，供测试与查询核对。
public final class AuditListener implements BorrowEventListener {

    private final List<BorrowSucceededEvent> audited = new ArrayList<>();

    @Override
    public void onBorrowSucceeded(BorrowSucceededEvent event) {
        audited.add(event);
    }

    public List<BorrowSucceededEvent> auditedEvents() {
        return List.copyOf(audited);
    }

    public int auditedCount() {
        return audited.size();
    }
}
