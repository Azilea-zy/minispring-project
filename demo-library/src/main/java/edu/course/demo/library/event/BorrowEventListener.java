package edu.course.demo.library.event;

// 借阅成功事件监听器（观察者模式），通知与审计各自实现，互不影响。
public interface BorrowEventListener {

    void onBorrowSucceeded(BorrowSucceededEvent event);
}
