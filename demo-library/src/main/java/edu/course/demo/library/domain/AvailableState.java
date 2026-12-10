package edu.course.demo.library.domain;

import edu.course.demo.library.exception.BookStateException;

/**
 * 可借状态：唯一允许借出的状态，借出后转为 BORROWED。
 */
public final class AvailableState implements BookState {

    public static final AvailableState INSTANCE = new AvailableState();

    private AvailableState() {
    }

    @Override
    public BorrowRecord borrow(Book book, BorrowRequest request, int loanDays) {
        book.transitionTo(BorrowedState.INSTANCE);
        return new BorrowRecord(book.bookId(), request.borrowerId(), loanDays);
    }

    @Override
    public void giveBack(Book book) {
        throw new BookStateException("图书 " + book.bookId() + " 当前为 AVAILABLE，不能归还");
    }

    @Override
    public String name() {
        return "AVAILABLE";
    }
}
