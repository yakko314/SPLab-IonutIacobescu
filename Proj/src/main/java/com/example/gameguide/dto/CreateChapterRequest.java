package com.example.gameguide.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateChapterRequest(
        @NotBlank(message = "Chapter title is required") String title,
        @Min(value = 0, message = "Order index must be non-negative") Integer orderIndex
) {
}
