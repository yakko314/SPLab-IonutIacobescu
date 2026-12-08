package com.example.gameguide.dto;

import com.example.gameguide.domain.BlockType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateTaskRequest(
        @NotBlank(message = "Task title is required") String title,
        @NotNull(message = "Block type is required") BlockType blockType,
        String content,
        @Min(value = 0, message = "Estimated minutes must be non-negative") int estimatedMinutes,
        boolean missable,
        boolean completed
) {
}
