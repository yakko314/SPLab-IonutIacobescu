package com.example.gameguide.visitor;

import com.example.gameguide.domain.AchievementTask;
import com.example.gameguide.domain.BlockType;
import com.example.gameguide.domain.GameGuide;
import com.example.gameguide.domain.GuideChapter;
import com.example.gameguide.dto.GuideSummaryDTO;
import com.example.gameguide.strategy.TimeEstimateStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * Concrete GoF Visitor that traverses the guide Composite tree to aggregate summary metrics,
 * missable warnings, and map image URLs.
 */
public class SummaryVisitor implements GuideVisitor {

    private Long guideId;
    private String guideTitle;
    private String platform;
    private String currentChapterTitle;

    private int totalChapters;
    private int totalTasks;
    private int completedTasks;
    private int totalEstimatedMinutes;
    private int missableCount;
    private final List<String> missableWarnings = new ArrayList<>();
    private final List<String> mapImages = new ArrayList<>();

    @Override
    public void visitGuide(GameGuide guide) {
        this.guideId = guide.getId();
        this.guideTitle = guide.getTitle();
        this.platform = guide.getPlatform();
    }

    @Override
    public void visitChapter(GuideChapter chapter) {
        this.totalChapters++;
        this.currentChapterTitle = chapter.getTitle();
    }

    @Override
    public void visitTask(AchievementTask task) {
        this.totalTasks++;
        if (task.isCompleted()) {
            this.completedTasks++;
        }
        this.totalEstimatedMinutes += task.getEstimatedMinutes();
        this.missableCount += task.getMissableCount();

        if (task.isMissable() || task.getBlockType() == BlockType.MISSABLE_WARNING) {
            this.missableWarnings.add(formatMissableWarning(task));
        }
        if (task.getBlockType() == BlockType.MAP_IMAGE
                && task.getContent() != null
                && !task.getContent().isBlank()) {
            this.mapImages.add(task.getContent().trim());
        }
    }

    private String formatMissableWarning(AchievementTask task) {
        String prefix = (currentChapterTitle != null && !currentChapterTitle.isBlank())
                ? "[" + currentChapterTitle + "] "
                : "";
        String detail = (task.getContent() != null && !task.getContent().isBlank())
                ? ": " + task.getContent().trim()
                : "";
        return prefix + task.getTitle() + detail;
    }

    public int getTotalChapters() {
        return totalChapters;
    }

    public int getTotalTasks() {
        return totalTasks;
    }

    public int getCompletedTasks() {
        return completedTasks;
    }

    public int getTotalEstimatedMinutes() {
        return totalEstimatedMinutes;
    }

    public int getMissableCount() {
        return missableCount;
    }

    public List<String> getMissableWarnings() {
        return List.copyOf(missableWarnings);
    }

    public List<String> getMapImages() {
        return List.copyOf(mapImages);
    }

    public GuideSummaryDTO toSummaryDTO(String mode, TimeEstimateStrategy strategy) {
        int adjustedMinutes = strategy.adjustMinutes(totalEstimatedMinutes);
        return new GuideSummaryDTO(
                guideId,
                guideTitle,
                platform,
                mode,
                totalChapters,
                totalTasks,
                completedTasks,
                totalEstimatedMinutes,
                adjustedMinutes,
                missableCount,
                List.copyOf(missableWarnings),
                List.copyOf(mapImages)
        );
    }
}
