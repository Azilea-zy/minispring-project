package edu.course.demo.library.event;

import edu.course.minispring.annotation.Qualifier;

import java.util.List;
import java.util.Objects;

//借阅成功事件发布器（观察者模式）：通知与审计解耦为两个监听器，
// 发布器只负责按注册顺序同步通知一次；借阅失败时工作流不调用 publish。

public final class BorrowEventPublisher {

    private final List<BorrowEventListener> listeners;

    public BorrowEventPublisher(@Qualifier("noticeListener") BorrowEventListener noticeListener,
                                @Qualifier("auditListener") BorrowEventListener auditListener) {
        Objects.requireNonNull(noticeListener, "noticeListener 不能为空");
        Objects.requireNonNull(auditListener, "auditListener 不能为空");
        this.listeners = List.of(noticeListener, auditListener);
    }

    public void publish(BorrowSucceededEvent event) {
        for (BorrowEventListener listener : listeners) {
            listener.onBorrowSucceeded(Objects.requireNonNull(event, "event 不能为空"));
        }
    }
}
