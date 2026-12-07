package com.example.gameguide.visitor;

import com.example.gameguide.domain.AchievementTask;
import com.example.gameguide.domain.GameGuide;
import com.example.gameguide.domain.GuideChapter;

/**
 * GoF Visitor interface for traversing the 3-level Composite guide tree.
 */
public interface GuideVisitor {

    void visitGuide(GameGuide guide);

    void visitChapter(GuideChapter chapter);

    void visitTask(AchievementTask task);
}
