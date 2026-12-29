package com.quocduy.library.controller;

import com.quocduy.library.dto.ApiResponse;
import com.quocduy.library.dto.CreateBookRequest;
import com.quocduy.library.dto.PageResponse;
import com.quocduy.library.dto.SearchBookRequest;
import com.quocduy.library.entity.Book;
import com.quocduy.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {
    private  final BookService bookService;
    public BookController(BookService bookService){
        this.bookService = bookService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Book> addBook(@Valid @RequestBody CreateBookRequest dto){
        return ApiResponse.success(HttpStatus.CREATED.value(), bookService.create(dto));
    }

    @GetMapping
    public ApiResponse<List<Book>> getAll(){
        return ApiResponse.success(HttpStatus.OK.value(), bookService.getAll());
    }

    @GetMapping("/{id}")
    public  ApiResponse<Book> getById(@PathVariable int id){
        return ApiResponse.success(HttpStatus.OK.value(),bookService.getById(id));
    }

    @GetMapping("/search")
    public  ApiResponse<PageResponse<Book>> searchBook(@Valid @ModelAttribute SearchBookRequest dto){
        return ApiResponse.success(HttpStatus.OK.value(),bookService.searchBook(dto));
    }

}
