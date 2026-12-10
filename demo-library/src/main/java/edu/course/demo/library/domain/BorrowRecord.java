package edu.course.demo.library.domain;

import java.util.Objects;

/**
 * 一条借阅成功记录：图书、借阅者与借期（天）。
 * 属于业务数据对象，由业务代码直接创建，不注册为 Bean。
 */
public record BorrowRecord(String bookId, String borrowerId, int loanDays) {

    public BorrowRecord {
        Objects.requireNonNull(bookId, "bookId 不能为空");
        Objects.requireNonNull(borrowerId, "borrowerId 不能为空");
        if (loanDays <= 0) {
            throw new IllegalArgumentException("借期必须大于 0 天: " + loanDays);
        }
    }
}
