package edu.course.demo.library.store;

import edu.course.demo.library.domain.Book;
import edu.course.demo.library.exception.NoSuchBookException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

// 图书目录：按图书标识保存 Book，借阅工作流通过它查找目标图书。

public final class BookCatalog {

    private final Map<String, Book> books = new LinkedHashMap<>();

    public void add(Book book) {
        Objects.requireNonNull(book, "book 不能为空");
        Book previous = books.putIfAbsent(book.bookId(), book);
        if (previous != null) {
            throw new IllegalStateException("图书标识已存在: " + book.bookId());
        }
    }

    /**
     * @throws NoSuchBookException 图书标识不存在
     */
    public Book find(String bookId) {
        Book book = books.get(Objects.requireNonNull(bookId, "bookId 不能为空"));
        if (book == null) {
            throw new NoSuchBookException("图书不存在: " + bookId);
        }
        return book;
    }

    public int size() {
        return books.size();
    }
}
