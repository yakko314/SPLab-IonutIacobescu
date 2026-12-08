package com.example.gameguide.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateGuideRequest(
        @NotBlank(message = "Guide title is required") String title,
        @NotBlank(message = "Platform is required") String platform
) {
}
