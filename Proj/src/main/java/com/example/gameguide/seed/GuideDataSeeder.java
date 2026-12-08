package com.example.gameguide.seed;

import com.example.gameguide.domain.AchievementTask;
import com.example.gameguide.domain.BlockType;
import com.example.gameguide.domain.GameGuide;
import com.example.gameguide.domain.GuideChapter;
import com.example.gameguide.repository.GameGuideRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Seeds the starter Super Mario 64 120-Star guide on startup when the database is empty.
 */
@Component
public class GuideDataSeeder implements CommandLineRunner {

    private final GameGuideRepository guideRepository;

    public GuideDataSeeder(GameGuideRepository guideRepository) {
        this.guideRepository = guideRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (guideRepository.count() > 0) {
            return;
        }

        GameGuide sm64 = new GameGuide(
                "Super Mario 64 - 120 Star Completionist Guide",
                "Nintendo 64"
        );

        GuideChapter bobOmbBattlefield = new GuideChapter("Course 1: Bob-omb Battlefield", 1);
        bobOmbBattlefield.addTask(new AchievementTask(
                "120-Star Segment Timing",
                BlockType.TIME_ESTIMATE,
                "Target 10-15 minutes to clear Stars 1-6 and the 100-Coin Star once the Wing Cap is unlocked.",
                15,
                false,
                true
        ));
        bobOmbBattlefield.addTask(new AchievementTask(
                "Star 1: Big Bob-omb on the Summit",
                BlockType.HINT,
                "Follow the dirt path up the spiral mountain, dodge the rolling Chain Chomps, and throw King Bob-omb onto the summit three times.",
                5,
                false,
                true
        ));
        bobOmbBattlefield.addTask(new AchievementTask(
                "Bob-omb Battlefield Red Coins Map",
                BlockType.MAP_IMAGE,
                "/images/bob-omb-battlefield-map.svg",
                10,
                false,
                false
        ));

        GuideChapter secretStars = new GuideChapter("Peach's Castle Secret Stars", 2);
        secretStars.addTask(new AchievementTask(
                "MIPS Rabbit 15-Star & 50-Star Checkpoints",
                BlockType.MISSABLE_WARNING,
                "Catch MIPS in the castle basement at 15 stars before triggering the 50-star spawn state so you can cleanly track both basement stars.",
                10,
                true,
                false
        ));
        secretStars.addTask(new AchievementTask(
                "Tower of the Wing Cap Switch & 8 Red Coins",
                BlockType.HINT,
                "Stand on the sun carpet in the main foyer with 10+ stars and look into the light beam to hit the Red Switch and grab all 8 Red Coins.",
                8,
                false,
                false
        ));

        sm64.addChapter(bobOmbBattlefield);
        sm64.addChapter(secretStars);

        guideRepository.save(sm64);
    }
}
