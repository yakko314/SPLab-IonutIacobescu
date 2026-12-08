package com.example.gameguide.service;

import com.example.gameguide.domain.AchievementTask;
import com.example.gameguide.domain.GameGuide;
import com.example.gameguide.domain.GuideChapter;
import com.example.gameguide.dto.CreateChapterRequest;
import com.example.gameguide.dto.CreateGuideRequest;
import com.example.gameguide.dto.CreateTaskRequest;
import com.example.gameguide.dto.GuideListItemDTO;
import com.example.gameguide.repository.AchievementTaskRepository;
import com.example.gameguide.repository.GameGuideRepository;
import com.example.gameguide.repository.GuideChapterRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class GuideService {

    private final GameGuideRepository guideRepository;
    private final GuideChapterRepository chapterRepository;
    private final AchievementTaskRepository taskRepository;

    public GuideService(
            GameGuideRepository guideRepository,
            GuideChapterRepository chapterRepository,
            AchievementTaskRepository taskRepository) {
        this.guideRepository = guideRepository;
        this.chapterRepository = chapterRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional
    public GameGuide createGuide(CreateGuideRequest request) {
        GameGuide guide = new GameGuide(request.title().trim(), request.platform().trim());
        return guideRepository.save(guide);
    }

    @Transactional
    public GuideChapter addChapter(Long guideId, CreateChapterRequest request) {
        GameGuide guide = guideRepository.findWithChaptersById(guideId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Guide not found: " + guideId));

        int orderIndex = request.orderIndex() != null
                ? request.orderIndex()
                : guide.getChapters().size() + 1;

        GuideChapter chapter = new GuideChapter(request.title().trim(), orderIndex);
        guide.addChapter(chapter);
        return chapterRepository.save(chapter);
    }

    @Transactional
    public AchievementTask addTask(Long chapterId, CreateTaskRequest request) {
        GuideChapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chapter not found: " + chapterId));

        String content = request.content() != null ? request.content().trim() : "";
        AchievementTask task = new AchievementTask(
                request.title().trim(),
                request.blockType(),
                content,
                request.estimatedMinutes(),
                request.missable(),
                request.completed()
        );
        chapter.addTask(task);
        return taskRepository.save(task);
    }

    @Transactional(readOnly = true)
    public List<GuideListItemDTO> listGuides() {
        return guideRepository.findAllByOrderByIdAsc().stream()
                .map(guide -> {
                    int chapterCount = guide.getChapters().size();
                    int taskCount = guide.getChapters().stream()
                            .mapToInt(chapter -> chapter.getTasks().size())
                            .sum();
                    return new GuideListItemDTO(
                            guide.getId(),
                            guide.getTitle(),
                            guide.getPlatform(),
                            chapterCount,
                            taskCount,
                            guide.getEstimatedMinutes(),
                            guide.getMissableCount()
                    );
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public GameGuide getGuideTree(Long guideId) {
        GameGuide guide = guideRepository.findWithChaptersById(guideId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Guide not found: " + guideId));
        chapterRepository.findWithTasksByGuideIdOrderByOrderIndexAscIdAsc(guideId);
        guide.getChapters().forEach(chapter -> chapter.getTasks().size());
        return guide;
    }
}
