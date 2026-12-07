package com.example.gameguide.domain;

import com.example.gameguide.visitor.GuideVisitor;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Leaf node representing a single achievement task or informational block inside a chapter.
 */
@Entity
@Table(name = "achievement_tasks")
public class AchievementTask implements GuideComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BlockType blockType;

    @Column(length = 2000)
    private String content;

    private int estimatedMinutes;

    private boolean missable;

    private boolean completed;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", nullable = false)
    @JsonIgnore
    private GuideChapter chapter;

    public AchievementTask() {
    }

    public AchievementTask(
            String title,
            BlockType blockType,
            String content,
            int estimatedMinutes,
            boolean missable,
            boolean completed) {
        this.title = title;
        this.blockType = blockType;
        this.content = content;
        this.estimatedMinutes = estimatedMinutes;
        this.missable = missable;
        this.completed = completed;
    }

    public Long getId() {
        return id;
    }

    @Override
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public BlockType getBlockType() {
        return blockType;
    }

    public void setBlockType(BlockType blockType) {
        this.blockType = blockType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Override
    public int getEstimatedMinutes() {
        return estimatedMinutes;
    }

    public void setEstimatedMinutes(int estimatedMinutes) {
        this.estimatedMinutes = estimatedMinutes;
    }

    public boolean isMissable() {
        return missable;
    }

    public void setMissable(boolean missable) {
        this.missable = missable;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public GuideChapter getChapter() {
        return chapter;
    }

    public void setChapter(GuideChapter chapter) {
        this.chapter = chapter;
    }

    @Override
    public int getMissableCount() {
        return missable ? 1 : 0;
    }

    @Override
    public void accept(GuideVisitor visitor) {
        visitor.visitTask(this);
    }
}
