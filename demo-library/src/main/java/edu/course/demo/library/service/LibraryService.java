package edu.course.demo.library.service;

import edu.course.demo.library.api.LibraryOperations;
import edu.course.demo.library.domain.Book;
import edu.course.demo.library.domain.BorrowRecord;
import edu.course.demo.library.domain.BorrowRequest;
import edu.course.demo.library.store.BookCatalog;
import edu.course.demo.library.store.BorrowRecordStore;
import edu.course.demo.library.workflow.AbstractBorrowWorkflow;
import edu.course.minispring.annotation.Monitored;

import java.util.Objects;

//借阅服务：对外实现 LibraryOperations，借阅委托给工作流，

public final class LibraryService implements LibraryOperations {

    private final AbstractBorrowWorkflow borrowWorkflow;

    private final BookCatalog bookCatalog;

    private final BorrowRecordStore recordStore;

    public LibraryService(AbstractBorrowWorkflow borrowWorkflow,
                          BookCatalog bookCatalog,
                          BorrowRecordStore recordStore) {
        this.borrowWorkflow = Objects.requireNonNull(borrowWorkflow, "borrowWorkflow 不能为空");
        this.bookCatalog = Objects.requireNonNull(bookCatalog, "bookCatalog 不能为空");
        this.recordStore = Objects.requireNonNull(recordStore, "recordStore 不能为空");
    }

    //被监控的借阅方法：经代理调用时输出日志与耗时。
    @Override
    @Monitored
    public BorrowRecord borrow(BorrowRequest request) {
        return borrowWorkflow.borrow(request);
    }

    @Override
    public void returnBook(String bookId) {
        Book book = bookCatalog.find(bookId);
        book.giveBack();
    }

    @Override
    public int borrowCount() {
        return recordStore.count();
    }
}
