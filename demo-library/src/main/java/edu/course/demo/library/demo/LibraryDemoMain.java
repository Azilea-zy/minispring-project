package edu.course.demo.library.demo;

import edu.course.demo.library.api.LibraryOperations;
import edu.course.demo.library.config.LibraryEmailConfig;
import edu.course.demo.library.config.LibrarySmsConfig;
import edu.course.demo.library.domain.BorrowRecord;
import edu.course.demo.library.domain.BorrowRequest;
import edu.course.demo.library.domain.RoleType;
import edu.course.demo.library.event.AuditListener;
import edu.course.demo.library.event.NoticeListener;
import edu.course.demo.library.exception.BookStateException;
import edu.course.demo.library.notice.MockEmailNoticeSender;
import edu.course.demo.library.thirdparty.LegacySmsClient;
import edu.course.minispring.MiniApplicationContext;

// 图书借阅演示入口：依次运行邮件渠道与短信渠道两套装配，

public final class LibraryDemoMain {

    private LibraryDemoMain() {
    }

    public static void main(String[] args) {
        runEmailChannelDemo();
        runSmsChannelDemo();
    }

    // 邮件渠道：学生借 14 天、教师借 30 天、重复借被拒、归还后可再借。
    private static void runEmailChannelDemo() {
        try (MiniApplicationContext context = LibraryEmailConfig.createStartedContext()) {
            LibraryOperations library = context.getBean(LibraryOperations.class);
            System.out.println("== 邮件渠道图书借阅演示 ==");
            System.out.println("学生借 B-1001: " + library.borrow(
                    new BorrowRequest("s-001", RoleType.STUDENT, "B-1001")));
            System.out.println("教师借 B-1002: " + library.borrow(
                    new BorrowRequest("t-001", RoleType.TEACHER, "B-1002")));

            try {
                library.borrow(new BorrowRequest("s-002", RoleType.STUDENT, "B-1001"));
            } catch (BookStateException e) {
                System.out.println("重复借阅被拒绝: " + e.getMessage());
            }

            library.returnBook("B-1001");
            System.out.println("B-1001 已归还，再次借出: " + library.borrow(
                    new BorrowRequest("s-003", RoleType.STUDENT, "B-1001")));

            MockEmailNoticeSender sender = context.getBean(MockEmailNoticeSender.class);
            System.out.println("模拟邮件通知: " + sender.sentNotices());
            AuditListener auditListener = context.getBean(AuditListener.class);
            System.out.println("审计事件次数: " + auditListener.auditedCount());
            System.out.println("借阅记录总数: " + library.borrowCount());
        }
    }

    //短信渠道：仅替换 noticeSender 为适配器，业务流程不变。
    private static void runSmsChannelDemo() {
        try (MiniApplicationContext context = LibrarySmsConfig.createStartedContext()) {
            LibraryOperations library = context.getBean(LibraryOperations.class);
            System.out.println("== 短信渠道图书借阅演示 ==");
            BorrowRecord record = library.borrow(
                    new BorrowRequest("s-201", RoleType.STUDENT, "B-1001"));
            System.out.println("借阅成功: " + record);

            LegacySmsClient smsClient = (LegacySmsClient) context.getBean("legacySmsClient");
            System.out.println("第三方 pushText 调用次数: " + smsClient.pushedCount());
            NoticeListener noticeListener = context.getBean(NoticeListener.class);
            System.out.println("通知监听器与借阅服务类型: "
                    + noticeListener.getClass().getSimpleName()
                    + ", " + library.getClass().getName());
        }
    }
}
