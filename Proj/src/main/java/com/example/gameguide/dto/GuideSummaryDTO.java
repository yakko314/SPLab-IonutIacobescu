package com.example.gameguide.dto;

import java.util.List;

public record GuideSummaryDTO(
        Long guideId,
        String guideTitle,
        String platform,
        String mode,
        int totalChapters,
        int totalTasks,
        int completedTasks,
        int totalEstimatedMinutes,
        int adjustedEstimatedMinutes,
        int missableCount,
        List<String> missableWarnings,
        List<String> mapImages
) {
}
