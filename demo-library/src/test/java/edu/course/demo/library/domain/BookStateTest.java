package edu.course.demo.library.domain;

import edu.course.demo.library.exception.BookStateException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

//状态模式下的借阅与归还规则。
class BookStateTest {

    private static final BorrowRequest REQUEST =
            new BorrowRequest("s-001", RoleType.STUDENT, "B-001");

    @Test
    void b02_onlyAvailableCanBeBorrowed() {
        Book book = new Book("B-001", "Java 核心技术");
        assertEquals("AVAILABLE", book.stateName());

        BorrowRecord record = book.borrow(REQUEST, 14);

        assertEquals(new BorrowRecord("B-001", "s-001", 14), record);
        assertEquals("BORROWED", book.stateName());
    }

    @Test
    void b04_borrowedBookRejectsRepeatedBorrowWithoutSideEffect() {
        Book book = new Book("B-001", "Java 核心技术");
        book.borrow(REQUEST, 14);

        assertThrows(BookStateException.class, () -> book.borrow(REQUEST, 14));

        assertEquals("BORROWED", book.stateName());
    }

    @Test
    void b04_maintenanceBookRejectsBorrowAndReturn() {
        Book book = new Book("B-001", "Java 核心技术", MaintenanceState.INSTANCE);

        assertThrows(BookStateException.class, () -> book.borrow(REQUEST, 14));
        assertThrows(BookStateException.class, book::giveBack);

        assertEquals("MAINTENANCE", book.stateName());
    }

    @Test
    void b05_onlyBorrowedCanBeReturnedAndThenBorrowedAgain() {
        Book availableBook = new Book("B-001", "Java 核心技术");
        assertThrows(BookStateException.class, availableBook::giveBack);

        Book borrowedBook = new Book("B-002", "设计模式");
        borrowedBook.borrow(REQUEST, 30);
        borrowedBook.giveBack();
        assertEquals("AVAILABLE", borrowedBook.stateName());

        BorrowRecord again = borrowedBook.borrow(REQUEST, 14);
        assertEquals(14, again.loanDays());
        assertEquals("BORROWED", borrowedBook.stateName());
    }
}
