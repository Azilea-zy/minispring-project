package edu.course.demo.library.event;

import edu.course.demo.library.domain.BorrowRecord;


// 借阅成功事件：只在借阅成功后由工作流同步发布一次。
public record BorrowSucceededEvent(BorrowRecord record) {

    public BorrowSucceededEvent {
        if (record == null) {
            throw new IllegalArgumentException("record 不能为空");
        }
    }

    public String bookId() {
        return record.bookId();
    }

    public String borrowerId() {
        return record.borrowerId();
    }

    public int loanDays() {
        return record.loanDays();
    }
}
