package edu.course.demo.library.policy;

import edu.course.demo.library.domain.RoleType;

/**
 * 借阅策略（策略模式）：不同身份适用不同借期规则。
 * 按每次请求的身份动态选择，而不是启动时固定。
 */
public interface BorrowPolicy {

    /**
     * @return 该策略适用的身份类别
     */
    RoleType supportedRole();

    /**
     * @return 可借天数
     */
    int loanDays();
}
