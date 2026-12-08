package com.example.gameguide.dto;

public record GuideListItemDTO(
        Long id,
        String title,
        String platform,
        int chapterCount,
        int taskCount,
        int estimatedMinutes,
        int missableCount
) {
}
