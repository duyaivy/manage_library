package com.quocduy.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateMemberRequest(
        @NotBlank(message = "Tên thành viên không được trống")
        @Size(max = 255, message = "Tên thành viên tối đa 255 ký tự")
        String name
) {}
