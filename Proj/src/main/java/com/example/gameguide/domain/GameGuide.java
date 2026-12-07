package com.example.gameguide.domain;

import com.example.gameguide.visitor.GuideVisitor;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Root Composite representing a full 100% / Platinum Trophy game guide.
 */
@Entity
@Table(name = "game_guides")
public class GameGuide implements GuideComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String platform;

    @OneToMany(mappedBy = "guide", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC, id ASC")
    private List<GuideChapter> chapters = new ArrayList<>();

    public GameGuide() {
    }

    public GameGuide(String title, String platform) {
        this.title = title;
        this.platform = platform;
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

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public List<GuideChapter> getChapters() {
        return chapters;
    }

    public void setChapters(List<GuideChapter> chapters) {
        this.chapters.clear();
        if (chapters != null) {
            for (GuideChapter chapter : chapters) {
                addChapter(chapter);
            }
        }
    }

    /**
     * Attaches a child chapter and maintains the bidirectional JPA association.
     */
    public void addChapter(GuideChapter chapter) {
        chapter.setGuide(this);
        this.chapters.add(chapter);
    }

    @Override
    public int getEstimatedMinutes() {
        return chapters.stream()
                .mapToInt(GuideComponent::getEstimatedMinutes)
                .sum();
    }

    @Override
    public int getMissableCount() {
        return chapters.stream()
                .mapToInt(GuideComponent::getMissableCount)
                .sum();
    }

    @Override
    public void accept(GuideVisitor visitor) {
        visitor.visitGuide(this);
        for (GuideChapter chapter : chapters) {
            chapter.accept(visitor);
        }
    }
}
