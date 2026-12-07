package com.example.gameguide.domain;

import com.example.gameguide.visitor.GuideVisitor;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Branch Composite representing an ordered chapter or level within a {@link GameGuide}.
 */
@Entity
@Table(name = "guide_chapters")
public class GuideChapter implements GuideComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private int orderIndex;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "guide_id", nullable = false)
    @JsonIgnore
    private GameGuide guide;

    @OneToMany(mappedBy = "chapter", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<AchievementTask> tasks = new ArrayList<>();

    public GuideChapter() {
    }

    public GuideChapter(String title, int orderIndex) {
        this.title = title;
        this.orderIndex = orderIndex;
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

    public int getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }

    public GameGuide getGuide() {
        return guide;
    }

    public void setGuide(GameGuide guide) {
        this.guide = guide;
    }

    public List<AchievementTask> getTasks() {
        return tasks;
    }

    public void setTasks(List<AchievementTask> tasks) {
        this.tasks.clear();
        if (tasks != null) {
            for (AchievementTask task : tasks) {
                addTask(task);
            }
        }
    }

    /**
     * Attaches a leaf task and maintains the bidirectional JPA association.
     */
    public void addTask(AchievementTask task) {
        task.setChapter(this);
        this.tasks.add(task);
    }

    @Override
    public int getEstimatedMinutes() {
        return tasks.stream()
                .mapToInt(GuideComponent::getEstimatedMinutes)
                .sum();
    }

    @Override
    public int getMissableCount() {
        return tasks.stream()
                .mapToInt(GuideComponent::getMissableCount)
                .sum();
    }

    @Override
    public void accept(GuideVisitor visitor) {
        visitor.visitChapter(this);
        for (AchievementTask task : tasks) {
            task.accept(visitor);
        }
    }
}
