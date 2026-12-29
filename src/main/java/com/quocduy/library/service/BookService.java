package com.quocduy.library.service;

import com.quocduy.library.dto.CreateBookRequest;
import com.quocduy.library.dto.PageResponse;
import com.quocduy.library.dto.SearchBookRequest;
import com.quocduy.library.entity.Book;
import com.quocduy.library.exception.BookNotFoundException;
import com.quocduy.library.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class BookService {
    private final BookRepository repository;

    public BookService(BookRepository repository) { this.repository = repository; }

    public Book create(CreateBookRequest r) {
        var book = new Book(repository.nextId(), r.title(), r.authors(), r.type(), r.quantity());
        repository.add(book);
        return book;
    }

    public List<Book> getAll() { return repository.getAll(); }

    public Book getById(int id){
        return repository.findById(id)
                .orElseThrow(()-> new BookNotFoundException(id));
    }
    public PageResponse<Book> searchBook(SearchBookRequest r){
        String search = switch (r.name()){
            case null -> null;
            case String s when s.isBlank() -> null;
            case String s -> s.trim().toLowerCase();
        };
        int limit = r.size();
        int offset = (r.page() -1) * r.size();
        List<Book> data = repository.searchBook(search, limit, offset);
        long totalItems = repository.countByKeyword(search);
        int totalPage = (int) Math.ceil((double) totalItems / limit);

        PageResponse.PageControl pageControl = new PageResponse.PageControl(r.page(), limit, totalPage);
        return new PageResponse<>(pageControl, data);
    }
}
