package edu.course.demo.library.workflow;

import edu.course.demo.library.domain.Book;
import edu.course.demo.library.domain.BorrowRequest;
import edu.course.demo.library.event.BorrowEventPublisher;
import edu.course.demo.library.exception.BookStateException;
import edu.course.demo.library.policy.BorrowPolicyRouter;
import edu.course.demo.library.store.BookCatalog;
import edu.course.demo.library.store.BorrowRecordStore;

//配额限制工作流：真实覆盖模板方法的扩展点，

public final class QuotaLimitedBorrowWorkflow extends AbstractBorrowWorkflow {

    //同一借阅者允许的最大同时在借数量。
    public static final int MAX_ACTIVE_LOANS = 2;

    public QuotaLimitedBorrowWorkflow(BookCatalog bookCatalog,
                                      BorrowPolicyRouter policyRouter,
                                      BorrowRecordStore recordStore,
                                      BorrowEventPublisher eventPublisher) {
        super(bookCatalog, policyRouter, recordStore, eventPublisher);
    }

    @Override
    protected void checkBorrowAllowed(BorrowRequest request, Book book) {
        int activeLoans = recordStore.findByBorrower(request.borrowerId()).size();
        if (activeLoans >= MAX_ACTIVE_LOANS) {
            throw new BookStateException("借阅者 " + request.borrowerId()
                    + " 在借数量已达上限 " + MAX_ACTIVE_LOANS + " 本，不能继续借阅");
        }
    }
}
