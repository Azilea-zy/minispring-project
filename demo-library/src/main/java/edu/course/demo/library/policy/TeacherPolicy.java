package edu.course.demo.library.policy;

import edu.course.demo.library.domain.RoleType;

/**
 * 教师策略：借期 30 天。
 */
public final class TeacherPolicy implements BorrowPolicy {

    public static final int LOAN_DAYS = 30;

    @Override
    public RoleType supportedRole() {
        return RoleType.TEACHER;
    }

    @Override
    public int loanDays() {
        return LOAN_DAYS;
    }
}
