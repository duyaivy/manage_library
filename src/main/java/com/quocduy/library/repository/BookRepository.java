package com.quocduy.library.repository;

import com.quocduy.library.entity.Book;
import com.quocduy.library.entity.BookType;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Repository
public class BookRepository implements com.quocduy.library.repository.Repository<Book, Integer>{
    private  final Map<Integer, Book> books = new ConcurrentHashMap<>();
    private  final AtomicInteger nextId = new AtomicInteger(1);

    public BookRepository() {
        add(new Book(nextId(), "Chí Phèo", List.of("Nam Cao"), BookType.NOVEL, 3));
        add(new Book(nextId(), "Toán 12", List.of("Bộ GD&ĐT"), BookType.TEXTBOOK, 5));
        add(new Book(nextId(), "Doraemon", List.of("Fujiko F. Fujio"), BookType.COMIC, 1));
    }

    public int nextId(){
        return  nextId.getAndIncrement();
    }
    @Override
    public List<Book> getAll() {
        return List.copyOf(books.values());
    }
    @Override
    public void add(Book b){
        books.put(b.getBookId(),b );
    }

    @Override
    public Optional<Book> findById(Integer id) {
            return Optional.ofNullable(books.get(id));
    }
    @Override
    public void remove(Book b){
        books.remove(b.getBookId());
    }

    private boolean matchesTitle(Book book, String keyword) {
        return keyword == null
                || (book.getTitle() != null && book.getTitle().toLowerCase().contains(keyword));
    }

    public List<Book> searchBook(String search, int limit, int offset) {
        return books.values().stream()
                .filter(b -> matchesTitle(b, search))
                .skip(offset)
                .limit(limit)
                .toList();
    }

    public int countByKeyword(String keyword) {
        return (int) books.values().stream()
                .filter(b -> matchesTitle(b, keyword))
                .count();
    }
}
