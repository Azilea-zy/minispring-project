package edu.course.demo.library.policy;

import edu.course.demo.library.domain.RoleType;

/**
 * 学生策略：借期 14 天。
 */
public final class StudentPolicy implements BorrowPolicy {

    public static final int LOAN_DAYS = 14;

    @Override
    public RoleType supportedRole() {
        return RoleType.STUDENT;
    }

    @Override
    public int loanDays() {
        return LOAN_DAYS;
    }
}
