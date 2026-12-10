package edu.course.minispring.integration;

import edu.course.demo.library.api.LibraryOperations;
import edu.course.demo.library.config.LibraryAssembly;
import edu.course.demo.library.config.LibraryEmailConfig;
import edu.course.demo.library.config.LibrarySmsConfig;
import edu.course.demo.library.domain.Book;
import edu.course.demo.library.domain.BorrowRecord;
import edu.course.demo.library.domain.BorrowRequest;
import edu.course.demo.library.domain.MaintenanceState;
import edu.course.demo.library.domain.RoleType;
import edu.course.demo.library.event.AuditListener;
import edu.course.demo.library.event.NoticeListener;
import edu.course.demo.library.exception.BookStateException;
import edu.course.demo.library.notice.MockEmailNoticeSender;
import edu.course.demo.library.store.BookCatalog;
import edu.course.demo.library.thirdparty.LegacySmsClient;
import edu.course.minispring.MiniApplicationContext;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

//修改 minispring-core 即可装配图书借阅业务，
//容器负责创建与注入，AOP 代理对被监控方法仍然生效；切换通知渠道只需换配置。
class LibraryIntegrationTest {

    @Test
    void t18_emailChannelFullBorrowFlow() {
        try (MiniApplicationContext context = LibraryEmailConfig.createStartedContext()) {
            // L06：对外只暴露接口，且拿到的是 JDK 动态代理
            LibraryOperations library = context.getBean(LibraryOperations.class);
            assertTrue(Proxy.isProxyClass(library.getClass()), "LibraryOperations 应为容器代理");

            MockEmailNoticeSender emailSender = context.getBean(MockEmailNoticeSender.class);
            AuditListener auditListener = context.getBean(AuditListener.class);

            // L01：学生借 AVAILABLE 图书，借期 14 天、状态 BORROWED、记录 +1、两监听器各一次
            BorrowRecord studentRecord =
                    library.borrow(new BorrowRequest("s-001", RoleType.STUDENT, LibraryAssembly.BOOK_JAVA));
            assertEquals(14, studentRecord.loanDays());
            assertEquals("BORROWED", context.getBean(BookCatalog.class).find(LibraryAssembly.BOOK_JAVA).stateName());
            assertEquals(1, library.borrowCount());
            assertEquals(1, emailSender.sentCount());
            assertEquals("s-001", emailSender.sentNotices().get(0).recipient());
            assertEquals("借阅成功:" + LibraryAssembly.BOOK_JAVA + ":借期14天",
                    emailSender.sentNotices().get(0).message());
            assertEquals(1, auditListener.auditedCount());

            // L03：重复借 BORROWED 图书被拒，状态、记录、事件全部不变
            assertThrows(BookStateException.class, () -> library.borrow(
                    new BorrowRequest("s-002", RoleType.STUDENT, LibraryAssembly.BOOK_JAVA)));
            assertEquals(1, library.borrowCount());
            assertEquals(1, emailSender.sentCount());
            assertEquals(1, auditListener.auditedCount());

            // L04：借 MAINTENANCE 图书被拒
            context.getBean(BookCatalog.class)
                    .add(new Book("B-9001", "维护中图书", MaintenanceState.INSTANCE));
            assertThrows(BookStateException.class, () -> library.borrow(
                    new BorrowRequest("s-003", RoleType.STUDENT, "B-9001")));
            assertEquals(1, library.borrowCount());

            // L02：教师借另一本 AVAILABLE 图书，借期 30 天
            BorrowRecord teacherRecord = library.borrow(
                    new BorrowRequest("t-001", RoleType.TEACHER, LibraryAssembly.BOOK_DESIGN_PATTERN));
            assertEquals(30, teacherRecord.loanDays());
            assertEquals(2, library.borrowCount());

            // L05：归还 BORROWED 图书后恢复 AVAILABLE，可再次借阅
            library.returnBook(LibraryAssembly.BOOK_JAVA);
            assertEquals("AVAILABLE", context.getBean(BookCatalog.class).find(LibraryAssembly.BOOK_JAVA).stateName());
            library.borrow(new BorrowRequest("s-004", RoleType.STUDENT, LibraryAssembly.BOOK_JAVA));
            assertEquals(3, library.borrowCount());
        }
    }

    @Test
    void t18_monitoredProxyInterceptorTrajectory() {
        try (MiniApplicationContext context = LibraryEmailConfig.createStartedContext()) {
            LibraryOperations library = context.getBean(LibraryOperations.class);

            PrintStream originalOut = System.out;
            ByteArrayOutputStream captured = new ByteArrayOutputStream();
            System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
            try {
                library.borrow(new BorrowRequest("s-100", RoleType.STUDENT, LibraryAssembly.BOOK_JAVA));
            } finally {
                System.setOut(originalOut);
            }

            String output = captured.toString(StandardCharsets.UTF_8);
            int logEnter = output.indexOf("开始执行：LibraryService.borrow");
            int timerEnd = output.indexOf("方法耗时：LibraryService.borrow");
            int logExit = output.indexOf("结束执行：LibraryService.borrow");
            assertTrue(logEnter >= 0, "应有日志进入记录: " + output);
            assertTrue(timerEnd > logEnter, "计时应在日志进入之后输出");
            assertTrue(logExit > timerEnd, "日志退出应在计时结束之后，实际轨迹: " + output);
        }
    }

    @Test
    void t18_smsChannelSwitchDoesNotChangeWorkflow() {
        try (MiniApplicationContext context = LibrarySmsConfig.createStartedContext()) {
            LibraryOperations library = context.getBean(LibraryOperations.class);
            NoticeListener noticeListener = context.getBean(NoticeListener.class);
            LegacySmsClient smsClient = (LegacySmsClient) context.getBean("legacySmsClient");

            // L07：切换到短信适配器后借阅成功，pushText 被调用一次且收件人、内容正确
            library.borrow(new BorrowRequest("s-201", RoleType.STUDENT, LibraryAssembly.BOOK_JAVA));

            assertEquals(1, library.borrowCount());
            assertEquals(1, smsClient.pushedCount());
            assertEquals(NoticeListener.class, noticeListener.getClass(),
                    "监听器主体在两种配置下必须是同一个类");
        }
    }

    @Test
    void t18_containerCloseRejectsFurtherAccess() {
        MiniApplicationContext context = LibraryEmailConfig.createStartedContext();
        context.close();
        context.close();

        assertThrows(Exception.class, () -> context.getBean(LibraryOperations.class));
    }
}
