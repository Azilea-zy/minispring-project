package edu.course.demo.library.policy;

import edu.course.demo.library.domain.RoleType;
import edu.course.demo.library.exception.UnsupportedRoleException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;

//学生 14 天、教师 30 天；路由器按每次请求的身份动态选择策略。

class BorrowPolicyTest {

    private final BorrowPolicyRouter router =
            new BorrowPolicyRouter(new StudentPolicy(), new TeacherPolicy());

    @Test
    void b01_studentLoans14Days() {
        assertEquals(14, router.select(RoleType.STUDENT).loanDays());
        assertEquals(RoleType.STUDENT, router.select(RoleType.STUDENT).supportedRole());
    }

    @Test
    void b01_teacherLoans30Days() {
        assertEquals(30, router.select(RoleType.TEACHER).loanDays());
        assertEquals(RoleType.TEACHER, router.select(RoleType.TEACHER).supportedRole());
    }

    @Test
    void routerSelectsDynamicallyPerRequest() {
        BorrowPolicy first = router.select(RoleType.STUDENT);
        BorrowPolicy second = router.select(RoleType.TEACHER);
        BorrowPolicy third = router.select(RoleType.STUDENT);

        assertSame(StudentPolicy.class, first.getClass());
        assertSame(TeacherPolicy.class, second.getClass());
        assertSame(first, third);
    }

    @Test
    void unknownRoleIsRejected() {
        assertThrows(UnsupportedRoleException.class, () -> router.select(null));
    }
}
