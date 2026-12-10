package edu.course.demo.library.workflow;

import edu.course.demo.library.domain.Book;
import edu.course.demo.library.domain.BorrowRecord;
import edu.course.demo.library.domain.BorrowRequest;
import edu.course.demo.library.event.BorrowEventPublisher;
import edu.course.demo.library.event.BorrowSucceededEvent;
import edu.course.demo.library.policy.BorrowPolicy;
import edu.course.demo.library.policy.BorrowPolicyRouter;
import edu.course.demo.library.store.BookCatalog;
import edu.course.demo.library.store.BorrowRecordStore;

import java.util.Objects;

/**
 * 借阅工作流（模板方法模式）：固定主流程为 校验 → 选策略 → 改状态 → 记录 → 发事件。
 * {@link #borrow(BorrowRequest)} 声明为 final，子类只能通过覆盖扩展点
 * {@link #checkBorrowAllowed(BorrowRequest, Book)} 增加规则，不能改变流程顺序。
 * 只有全部步骤成功才会写记录、发布事件；任一步骤失败则状态、记录、事件都不变。
 */
public abstract class AbstractBorrowWorkflow {

    protected final BookCatalog bookCatalog;

    protected final BorrowPolicyRouter policyRouter;

    protected final BorrowRecordStore recordStore;

    protected final BorrowEventPublisher eventPublisher;

    protected AbstractBorrowWorkflow(BookCatalog bookCatalog,
                                     BorrowPolicyRouter policyRouter,
                                     BorrowRecordStore recordStore,
                                     BorrowEventPublisher eventPublisher) {
        this.bookCatalog = Objects.requireNonNull(bookCatalog, "bookCatalog 不能为空");
        this.policyRouter = Objects.requireNonNull(policyRouter, "policyRouter 不能为空");
        this.recordStore = Objects.requireNonNull(recordStore, "recordStore 不能为空");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "eventPublisher 不能为空");
    }

    //借阅主流程，顺序固定，子类不能改写。
    public final BorrowRecord borrow(BorrowRequest request) {
        Book book = bookCatalog.find(request.bookId());
        checkBorrowAllowed(request, book);

        //根据角色选择策略
        BorrowPolicy policy = policyRouter.select(request.role());
        int loanDays = policy.loanDays();
        
        //借阅图书
        BorrowRecord record = book.borrow(request, loanDays);
        recordStore.save(record);
        //发布借阅成功事件
        eventPublisher.publish(new BorrowSucceededEvent(record));
        return record;
    }

    //模板方法扩展点：子类覆盖以增加额外校验（如借阅配额）。
    protected void checkBorrowAllowed(BorrowRequest request, Book book) {
        // 默认无附加限制
    }
}
