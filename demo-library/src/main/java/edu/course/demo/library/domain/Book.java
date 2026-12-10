package edu.course.demo.library.domain;

import java.util.Objects;

/**
 * 图书聚合：把借出与归还的行为委托给当前状态对象（状态模式），
 * 自身只保存标识、书名与状态引用。借阅规则的变化不会扩散到工作流与策略。
 */
public final class Book {

    private final String bookId;

    private final String title;

    private BookState state;

    public Book(String bookId, String title) {
        this(bookId, title, AvailableState.INSTANCE);
    }

    public Book(String bookId, String title, BookState initialState) {
        this.bookId = Objects.requireNonNull(bookId, "bookId 不能为空");
        this.title = Objects.requireNonNull(title, "title 不能为空");
        this.state = Objects.requireNonNull(initialState, "initialState 不能为空");
    }

    /**
     * 借出：委托给当前状态；不允许借出时抛异常且状态不变。
     */
    public BorrowRecord borrow(BorrowRequest request, int loanDays) {
        return state.borrow(this, request, loanDays);
    }

    /**
     * 归还：委托给当前状态；不允许归还时抛异常且状态不变。
     */
    public void giveBack() {
        state.giveBack(this);
    }

    /**
     * 仅供 domain 包内的状态对象执行状态迁移。
     */
    void transitionTo(BookState nextState) {
        this.state = Objects.requireNonNull(nextState, "nextState 不能为空");
    }

    public String bookId() {
        return bookId;
    }

    public String title() {
        return title;
    }

    public String stateName() {
        return state.name();
    }
}
