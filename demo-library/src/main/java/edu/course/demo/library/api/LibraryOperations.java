package edu.course.demo.library.api;

import edu.course.demo.library.domain.BorrowRecord;
import edu.course.demo.library.domain.BorrowRequest;

//图书借阅系统对外接口：容器只暴露本接口（配合 JDK 动态代理增强），
public interface LibraryOperations {

    /**
     * 借阅：校验图书状态与身份策略，成功后返回借阅记录。
     *
     * @throws edu.course.demo.library.exception.BookStateException 图书当前状态不允许借出
     * @throws edu.course.demo.library.exception.NoSuchBookException 图书不存在
     * @throws edu.course.demo.library.exception.UnsupportedRoleException 身份无对应策略
     */
    BorrowRecord borrow(BorrowRequest request);

    /**
     * 归还：只有 BORROWED 图书允许归还，归还后恢复 AVAILABLE。
     *
     * @throws edu.course.demo.library.exception.BookStateException 图书当前状态不允许归还
     * @throws edu.course.demo.library.exception.NoSuchBookException 图书不存在
     */
    void returnBook(String bookId);

    /**
     * @return 当前借阅记录总数
     */
    int borrowCount();
}
