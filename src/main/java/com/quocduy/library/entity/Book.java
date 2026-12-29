package com.quocduy.library.entity;

import com.quocduy.library.exception.BookUnavailableException;
import lombok.Getter;
import lombok.Setter;
import java.util.List;


@Getter
@Setter
public class Book {
    private int bookId;
    private String title;
    private List<String> authors;
    private BookType type;
    private int quantity = 0;


    public Book(int bookId, String title, List<String> authors, BookType type, int quantity) {
        if (quantity < 0) throw new IllegalArgumentException("Số lượng không được âm");
        this.bookId = bookId;
        this.title = title;
        this.authors = List.copyOf(authors);
        this.type = type;
        this.quantity = quantity;
    }

    public void borrowOne(){
        if (this.quantity <=0) throw new BookUnavailableException(this.title);
        this.quantity --;
    }
    public void returnOne(){

        this.quantity ++;
    }


}
