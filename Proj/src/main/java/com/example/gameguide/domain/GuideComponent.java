package com.example.gameguide.domain;

import com.example.gameguide.visitor.GuideVisitor;

/**
 * GoF Composite component interface implemented by GameGuide, GuideChapter, and AchievementTask.
 */
public interface GuideComponent {

    String getTitle();

    int getEstimatedMinutes();

    int getMissableCount();

    void accept(GuideVisitor visitor);
}
