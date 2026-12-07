package com.example.gameguide.repository;

import com.example.gameguide.domain.AchievementTask;
import com.example.gameguide.domain.BlockType;
import com.example.gameguide.domain.GameGuide;
import com.example.gameguide.domain.GuideChapter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class GameGuideRepositoryTest {

    @Autowired
    private GameGuideRepository guideRepository;

    @Autowired
    private GuideChapterRepository chapterRepository;

    @Autowired
    private AchievementTaskRepository taskRepository;

    @Test
    void savesAndQueriesFullThreeLevelTreeWithOrdering() {
        GameGuide guide = new GameGuide("Demon's Souls", "PS5");

        GuideChapter lateChapter = new GuideChapter("World 2", 2);
        lateChapter.addTask(new AchievementTask("Flamelurker", BlockType.HINT, "Use magic", 20, false, false));

        GuideChapter earlyChapter = new GuideChapter("World 1", 1);
        earlyChapter.addTask(new AchievementTask("White Tendency", BlockType.MISSABLE_WARNING, "Stay in soul form", 15, true, false));

        guide.addChapter(lateChapter);
        guide.addChapter(earlyChapter);

        GameGuide saved = guideRepository.saveAndFlush(guide);

        assertThat(saved.getId()).isNotNull();
        assertThat(guideRepository.count()).isEqualTo(1);
        assertThat(chapterRepository.count()).isEqualTo(2);
        assertThat(taskRepository.count()).isEqualTo(2);

        List<GuideChapter> chapters = chapterRepository.findWithTasksByGuideIdOrderByOrderIndexAscIdAsc(saved.getId());
        assertThat(chapters)
                .extracting(GuideChapter::getTitle)
                .containsExactly("World 1", "World 2");
        assertThat(chapters.get(0).getTasks()).hasSize(1);
        assertThat(chapters.get(0).getTasks().get(0).getBlockType()).isEqualTo(BlockType.MISSABLE_WARNING);
    }
}
