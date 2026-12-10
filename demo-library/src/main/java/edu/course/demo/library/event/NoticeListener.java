package edu.course.demo.library.event;

import edu.course.demo.library.notice.NoticeSender;
import edu.course.minispring.annotation.Qualifier;

import java.util.Objects;

//通知监听器：把借阅成功消息交给 NoticeSender 发送给借阅者。

public final class NoticeListener implements BorrowEventListener {

    private final NoticeSender noticeSender;

    public NoticeListener(@Qualifier("noticeSender") NoticeSender noticeSender) {
        this.noticeSender = Objects.requireNonNull(noticeSender, "noticeSender 不能为空");
    }

    @Override
    public void onBorrowSucceeded(BorrowSucceededEvent event) {
        noticeSender.send(event.borrowerId(),
                "借阅成功:" + event.bookId() + ":借期" + event.loanDays() + "天");
    }
}
