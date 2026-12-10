package edu.course.demo.library.domain;

import edu.course.demo.library.exception.BookStateException;

/**
 * 维护中状态：借出与归还均被拒绝。
 */
public final class MaintenanceState implements BookState {

    public static final MaintenanceState INSTANCE = new MaintenanceState();

    private MaintenanceState() {
    }

    @Override
    public BorrowRecord borrow(Book book, BorrowRequest request, int loanDays) {
        throw new BookStateException("图书 " + book.bookId() + " 当前为 MAINTENANCE，不能借出");
    }

    @Override
    public void giveBack(Book book) {
        throw new BookStateException("图书 " + book.bookId() + " 当前为 MAINTENANCE，不能归还");
    }

    @Override
    public String name() {
        return "MAINTENANCE";
    }
}
