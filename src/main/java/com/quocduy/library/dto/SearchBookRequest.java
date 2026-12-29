package com.quocduy.library.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record SearchBookRequest (
        @Min(value = 1, message = "Trang khong duoc nho hon 1")
        Integer page,

        @Min(value = 1, message = "Size khong duoc nho hon 1")
        @Max(value = 100, message = "Size khong duoc lon hon 100")
        Integer size,

        @Size(max = 100, min=3, message = "Ten tim kiem phai tu 3 den 100 ki tu")
        String name
){
    public SearchBookRequest{
        if (page == null) page = 1;
        if (size == null) size = 10;
    }
}
