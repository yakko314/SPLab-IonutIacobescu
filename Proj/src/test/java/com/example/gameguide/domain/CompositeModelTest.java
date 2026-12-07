package com.example.gameguide.domain;

import com.example.gameguide.visitor.GuideVisitor;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CompositeModelTest {

    @Test
    void compositeAggregatesEstimatedMinutesAndMissablesAcrossTree() {
        GameGuide guide = new GameGuide("Super Mario 64", "Nintendo 64");

        GuideChapter chapter1 = new GuideChapter("Course 1", 1);
        chapter1.addTask(new AchievementTask("Timing", BlockType.TIME_ESTIMATE, "15 min", 15, false, true));
        chapter1.addTask(new AchievementTask("Summit Star", BlockType.HINT, "Use cannon", 5, false, false));

        GuideChapter chapter2 = new GuideChapter("Castle Secrets", 2);
        chapter2.addTask(new AchievementTask("MIPS", BlockType.MISSABLE_WARNING, "Before 50 stars", 10, true, false));
        chapter2.addTask(new AchievementTask("Wing Cap", BlockType.HINT, "Red switch", 8, true, true));

        guide.addChapter(chapter1);
        guide.addChapter(chapter2);

        assertThat(chapter1.getEstimatedMinutes()).isEqualTo(20);
        assertThat(chapter1.getMissableCount()).isZero();
        assertThat(chapter2.getEstimatedMinutes()).isEqualTo(18);
        assertThat(chapter2.getMissableCount()).isEqualTo(2);

        assertThat(guide.getEstimatedMinutes()).isEqualTo(38);
        assertThat(guide.getMissableCount()).isEqualTo(2);
    }

    @Test
    void acceptTraversesGuideChaptersAndTasksInDepthFirstOrder() {
        GameGuide guide = new GameGuide("Test Guide", "PS5");
        GuideChapter chapter = new GuideChapter("Chapter 1", 1);
        AchievementTask task = new AchievementTask("Task 1", BlockType.HINT, "Tip", 5, false, false);
        chapter.addTask(task);
        guide.addChapter(chapter);

        List<String> visited = new ArrayList<>();
        guide.accept(new GuideVisitor() {
            @Override
            public void visitGuide(GameGuide g) {
                visited.add("guide:" + g.getTitle());
            }

            @Override
            public void visitChapter(GuideChapter c) {
                visited.add("chapter:" + c.getTitle());
            }

            @Override
            public void visitTask(AchievementTask t) {
                visited.add("task:" + t.getTitle());
            }
        });

        assertThat(visited).containsExactly(
                "guide:Test Guide",
                "chapter:Chapter 1",
                "task:Task 1"
        );
    }
}
