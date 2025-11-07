package com.example.bookshelf.author;

import jakarta.validation.constraints.*;

public record AuthorDto(
        @NotBlank @Size(min = 3) String name,
        @Email String email,
        @Min(value = 1900, message = "Year must be after 1900")
        @Max(value = 2026, message = "Year must be before 2026")
        Integer birthYear
) {
}
