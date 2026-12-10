package edu.course.demo.library.domain;

import edu.course.demo.library.exception.BookStateException;

/**
 * 已借出状态：唯一允许归还的状态，归还后恢复 AVAILABLE；重复借阅被拒绝。
 */
public final class BorrowedState implements BookState {

    public static final BorrowedState INSTANCE = new BorrowedState();

    private BorrowedState() {
    }

    @Override
    public BorrowRecord borrow(Book book, BorrowRequest request, int loanDays) {
        throw new BookStateException("图书 " + book.bookId() + " 当前为 BORROWED，不能重复借出");
    }

    @Override
    public void giveBack(Book book) {
        book.transitionTo(AvailableState.INSTANCE);
    }

    @Override
    public String name() {
        return "BORROWED";
    }
}
