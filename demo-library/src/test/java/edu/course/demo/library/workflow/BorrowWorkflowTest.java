package edu.course.demo.library.workflow;

import edu.course.demo.library.domain.Book;
import edu.course.demo.library.domain.BorrowRecord;
import edu.course.demo.library.domain.BorrowRequest;
import edu.course.demo.library.domain.RoleType;
import edu.course.demo.library.event.AuditListener;
import edu.course.demo.library.event.BorrowEventPublisher;
import edu.course.demo.library.event.NoticeListener;
import edu.course.demo.library.exception.BookStateException;
import edu.course.demo.library.notice.MockEmailNoticeSender;
import edu.course.demo.library.policy.BorrowPolicyRouter;
import edu.course.demo.library.policy.StudentPolicy;
import edu.course.demo.library.policy.TeacherPolicy;
import edu.course.demo.library.store.BookCatalog;
import edu.course.demo.library.store.BorrowRecordStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * T15/B03/B06：工作流主流程、事件恰好一次、失败零副作用、配额扩展点。
 * 全部使用真实业务对象组装，不依赖容器。
 */
class BorrowWorkflowTest {

    private BookCatalog catalog;

    private BorrowRecordStore recordStore;

    private MockEmailNoticeSender emailSender;

    private AuditListener auditListener;

    private AbstractBorrowWorkflow standardWorkflow;

    @BeforeEach
    void setUp() {
        catalog = new BookCatalog();
        catalog.add(new Book("B-001", "Java 核心技术"));
        catalog.add(new Book("B-002", "设计模式"));
        catalog.add(new Book("B-003", "重构"));
        recordStore = new BorrowRecordStore();
        emailSender = new MockEmailNoticeSender();
        auditListener = new AuditListener();
        BorrowEventPublisher publisher =
                new BorrowEventPublisher(new NoticeListener(emailSender), auditListener);
        standardWorkflow = new StandardBorrowWorkflow(catalog,
                new BorrowPolicyRouter(new StudentPolicy(), new TeacherPolicy()),
                recordStore, publisher);
    }

    @Test
    void t15_studentGets14DaysAndTeacherGets30Days() {
        BorrowRecord studentRecord =
                standardWorkflow.borrow(new BorrowRequest("s-001", RoleType.STUDENT, "B-001"));
        BorrowRecord teacherRecord =
                standardWorkflow.borrow(new BorrowRequest("t-001", RoleType.TEACHER, "B-002"));

        assertEquals(14, studentRecord.loanDays());
        assertEquals(30, teacherRecord.loanDays());
        assertEquals("BORROWED", catalog.find("B-001").stateName());
        assertEquals("BORROWED", catalog.find("B-002").stateName());
        assertEquals(2, recordStore.count());
    }

    @Test
    void b03_successAddsRecordWithBorrowerBookAndLoanDays() {
        BorrowRecord record =
                standardWorkflow.borrow(new BorrowRequest("s-001", RoleType.STUDENT, "B-001"));

        assertEquals(new BorrowRecord("B-001", "s-001", 14), record);
        assertEquals(1, recordStore.findByBorrower("s-001").size());
    }

    @Test
    void b06_eventNotifiesEachListenerExactlyOnceOnSuccess() {
        standardWorkflow.borrow(new BorrowRequest("s-001", RoleType.STUDENT, "B-001"));

        assertEquals(1, emailSender.sentCount());
        assertEquals("s-001", emailSender.sentNotices().get(0).recipient());
        assertEquals("借阅成功:B-001:借期14天", emailSender.sentNotices().get(0).message());
        assertEquals(1, auditListener.auditedCount());
        assertEquals("B-001", auditListener.auditedEvents().get(0).bookId());
    }

    @Test
    void b06_failureProducesNoRecordAndNoEvent() {
        standardWorkflow.borrow(new BorrowRequest("s-000", RoleType.STUDENT, "B-001"));

        assertThrows(BookStateException.class,
                () -> standardWorkflow.borrow(new BorrowRequest("s-001", RoleType.STUDENT, "B-001")));

        assertEquals(1, recordStore.count(), "失败的借阅不能新增记录");
        assertEquals(1, emailSender.sentCount(), "失败的借阅不能发布成功事件");
        assertEquals(1, auditListener.auditedCount());
    }

    @Test
    void quotaLimitedWorkflowOverridesExtensionPoint() {
        AbstractBorrowWorkflow quotaWorkflow = new QuotaLimitedBorrowWorkflow(catalog,
                new BorrowPolicyRouter(new StudentPolicy(), new TeacherPolicy()),
                recordStore, new BorrowEventPublisher(new NoticeListener(emailSender), auditListener));

        quotaWorkflow.borrow(new BorrowRequest("s-001", RoleType.STUDENT, "B-001"));
        quotaWorkflow.borrow(new BorrowRequest("s-001", RoleType.STUDENT, "B-002"));

        assertThrows(BookStateException.class,
                () -> quotaWorkflow.borrow(new BorrowRequest("s-001", RoleType.STUDENT, "B-003")));

        assertEquals(2, recordStore.count(), "被拒绝的借阅不能新增记录");
        assertEquals("AVAILABLE", catalog.find("B-003").stateName(), "被拒绝的图书状态不变");
        assertEquals(2, emailSender.sentCount(), "被拒绝的借阅不发布成功事件");
    }

    @Test
    void missingBookIsRejected() {
        assertThrows(Exception.class,
                () -> standardWorkflow.borrow(new BorrowRequest("s-001", RoleType.STUDENT, "B-404")));
        assertEquals(0, recordStore.count());
        assertEquals(0, emailSender.sentCount());
    }
}
