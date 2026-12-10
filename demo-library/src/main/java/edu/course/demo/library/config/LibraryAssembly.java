package edu.course.demo.library.config;

import edu.course.demo.library.domain.Book;
import edu.course.demo.library.domain.MaintenanceState;
import edu.course.demo.library.event.AuditListener;
import edu.course.demo.library.event.BorrowEventPublisher;
import edu.course.demo.library.event.NoticeListener;
import edu.course.demo.library.policy.BorrowPolicyRouter;
import edu.course.demo.library.policy.StudentPolicy;
import edu.course.demo.library.policy.TeacherPolicy;
import edu.course.demo.library.service.LibraryService;
import edu.course.demo.library.store.BookCatalog;
import edu.course.demo.library.store.BorrowRecordStore;
import edu.course.demo.library.workflow.StandardBorrowWorkflow;
import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.aop.ProxyFactory;
import edu.course.minispring.scope.ScopeType;

//两套容器配置共用的装配步骤：显式注册全部业务 Bean 并安装 AOP 后处理器。
 //通知渠道相关的 noticeSender 由各配置自行注册，实现渠道切换。
 
public final class LibraryAssembly {

    //预置图书标识。
    public static final String BOOK_JAVA = "B-1001";
    public static final String BOOK_DESIGN_PATTERN = "B-1002";
    public static final String BOOK_MAINTENANCE = "B-1003";

    private LibraryAssembly() {
    }

    //注册借阅业务核心 Bean；全部默认 SINGLETON。
    static void registerCoreBeans(MiniApplicationContext context) {
        context.register("bookCatalog", BookCatalog.class, ScopeType.SINGLETON);
        context.register("borrowRecordStore", BorrowRecordStore.class, ScopeType.SINGLETON);
        context.register("studentPolicy", StudentPolicy.class, ScopeType.SINGLETON);
        context.register("teacherPolicy", TeacherPolicy.class, ScopeType.SINGLETON);
        context.register("borrowPolicyRouter", BorrowPolicyRouter.class, ScopeType.SINGLETON);
        context.register("borrowEventPublisher", BorrowEventPublisher.class, ScopeType.SINGLETON);
        context.register("noticeListener", NoticeListener.class, ScopeType.SINGLETON);
        context.register("auditListener", AuditListener.class, ScopeType.SINGLETON);
        context.register("standardBorrowWorkflow", StandardBorrowWorkflow.class, ScopeType.SINGLETON);
        context.register("libraryService", LibraryService.class, ScopeType.SINGLETON);
    }

    //安装 B 部分的代理后处理器：必须在 start() 之前（NEW 状态）调用。
    static void installProxyPostProcessor(MiniApplicationContext context) {
        context.setBeanPostProcessor(new ProxyFactory());
    }

    //预置三本图书：两本可借、一本维护中。图书是领域数据对象，直接 new 后放入目录。
    static void seedBooks(MiniApplicationContext context) {
        BookCatalog catalog = context.getBean(BookCatalog.class);
        catalog.add(new Book(BOOK_JAVA, "Java 核心技术"));
        catalog.add(new Book(BOOK_DESIGN_PATTERN, "设计模式"));
        catalog.add(new Book(BOOK_MAINTENANCE, "重构", MaintenanceState.INSTANCE));
    }
}
