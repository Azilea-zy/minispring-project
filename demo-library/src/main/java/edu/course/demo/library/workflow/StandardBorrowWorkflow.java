package edu.course.demo.library.workflow;

import edu.course.demo.library.event.BorrowEventPublisher;
import edu.course.demo.library.policy.BorrowPolicyRouter;
import edu.course.demo.library.store.BookCatalog;
import edu.course.demo.library.store.BorrowRecordStore;

//标准借阅工作流,不附加任何额外校验

public final class StandardBorrowWorkflow extends AbstractBorrowWorkflow {

    public StandardBorrowWorkflow(BookCatalog bookCatalog,
                                  BorrowPolicyRouter policyRouter,
                                  BorrowRecordStore recordStore,
                                  BorrowEventPublisher eventPublisher) {
        super(bookCatalog, policyRouter, recordStore, eventPublisher);
    }
}
