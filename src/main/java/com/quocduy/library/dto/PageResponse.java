package com.quocduy.library.dto;

import java.util.List;

public record PageResponse<T>(
        PageControl control,
        List<T> data
) {
    public record PageControl(
            Integer page,
            Integer size,
            Integer total
    ){};
}
