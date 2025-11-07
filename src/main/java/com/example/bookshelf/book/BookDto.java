package com.example.bookshelf.book;

import jakarta.validation.constraints.*;

public record BookDto(
        @NotBlank String title,
        @Size(min = 10, max = 13) String isbn,
        @Min(value = 1450, message = "Year must be after 1450")
        @Max(2025) Integer publishYear,
        @Positive Double price,
        @NotNull Long authorId
) {
}
