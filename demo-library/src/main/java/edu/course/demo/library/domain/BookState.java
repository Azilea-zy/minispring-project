package edu.course.demo.library.domain;

/**
 * 图书状态（状态模式）。
 * 借阅与归还的行为由当前状态对象决定：只有 AVAILABLE 允许借出，
 * 只有 BORROWED 允许归还；拒绝时抛出异常且不改变任何状态。
 */
public interface BookState {

    /**
     * @return 借阅成功后生成的借阅记录
     * @throws edu.course.demo.library.exception.BookStateException 当前状态不允许借出
     */
    BorrowRecord borrow(Book book, BorrowRequest request, int loanDays);

    /**
     * @throws edu.course.demo.library.exception.BookStateException 当前状态不允许归还
     */
    void giveBack(Book book);

    /**
     * @return 状态名称：AVAILABLE / BORROWED / MAINTENANCE
     */
    String name();
}
