package edu.course.demo.library.policy;

import edu.course.demo.library.domain.RoleType;
import edu.course.demo.library.exception.UnsupportedRoleException;
import edu.course.minispring.annotation.Qualifier;

import java.util.Map;
import java.util.Objects;

/**
 * 借阅策略路由器：按每次请求的身份动态选择策略（策略模式的选择器）。
 * 两个同类型候选通过 @Qualifier 显式指定，新增身份时只需增加策略与注册。
 */
public final class BorrowPolicyRouter {

    private final Map<RoleType, BorrowPolicy> policies;

    public BorrowPolicyRouter(@Qualifier("studentPolicy") BorrowPolicy studentPolicy,
                              @Qualifier("teacherPolicy") BorrowPolicy teacherPolicy) {
        Objects.requireNonNull(studentPolicy, "studentPolicy 不能为空");
        Objects.requireNonNull(teacherPolicy, "teacherPolicy 不能为空");
        this.policies = Map.of(
                RoleType.STUDENT, studentPolicy,
                RoleType.TEACHER, teacherPolicy
        );
    }

    /**
     * @throws UnsupportedRoleException 身份为空或该身份没有注册对应策略
     */
    public BorrowPolicy select(RoleType role) {
        BorrowPolicy policy = role == null ? null : policies.get(role);
        if (policy == null) {
            throw new UnsupportedRoleException("身份 " + role + " 没有对应的借阅策略");
        }
        return policy;
    }
}
