package edu.course.demo.library.domain;

import java.util.Objects;

/**
 * 一次借阅请求：借阅者标识、身份类别与图书标识。
 * 属于业务数据对象，由业务代码直接创建，不注册为 Bean。
 */
public record BorrowRequest(String borrowerId, RoleType role, String bookId) {

    public BorrowRequest {
        Objects.requireNonNull(borrowerId, "borrowerId 不能为空");
        Objects.requireNonNull(role, "role 不能为空");
        Objects.requireNonNull(bookId, "bookId 不能为空");
    }
}
