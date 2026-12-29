package com.quocduy.library.dto;

import com.quocduy.library.entity.BookType;
import jakarta.validation.constraints.*;
import java.util.List;

public record CreateBookRequest(
        @NotBlank(message = "Tên sách không được trống") String title,
        @NotEmpty(message = "Cần ít nhất 1 tác giả") List<@NotBlank String> authors,
        @NotNull(message = "Thiếu loại sách") BookType type,
        @NotNull @Min(value = 0, message = "Số lượng không được âm") Integer quantity
) {}