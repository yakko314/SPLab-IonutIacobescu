package com.example.gameguide.controller;

import com.example.gameguide.domain.AchievementTask;
import com.example.gameguide.domain.GameGuide;
import com.example.gameguide.domain.GuideChapter;
import com.example.gameguide.dto.CreateChapterRequest;
import com.example.gameguide.dto.CreateGuideRequest;
import com.example.gameguide.dto.CreateTaskRequest;
import com.example.gameguide.dto.GuideListItemDTO;
import com.example.gameguide.dto.GuideSummaryDTO;
import com.example.gameguide.service.GuideService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class GuideController {

    private final GuideService guideService;

    public GuideController(GuideService guideService) {
        this.guideService = guideService;
    }

    @PostMapping("/guides")
    @ResponseStatus(HttpStatus.CREATED)
    public GameGuide createGuide(@Valid @RequestBody CreateGuideRequest request) {
        return guideService.createGuide(request);
    }

    @PostMapping("/guides/{guideId}/chapters")
    @ResponseStatus(HttpStatus.CREATED)
    public GuideChapter addChapter(
            @PathVariable Long guideId,
            @Valid @RequestBody CreateChapterRequest request) {
        return guideService.addChapter(guideId, request);
    }

    @PostMapping("/chapters/{chapterId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public AchievementTask addTask(
            @PathVariable Long chapterId,
            @Valid @RequestBody CreateTaskRequest request) {
        return guideService.addTask(chapterId, request);
    }

    @GetMapping("/guides")
    public List<GuideListItemDTO> listGuides() {
        return guideService.listGuides();
    }

    @GetMapping("/guides/{guideId}")
    public GameGuide getGuideTree(@PathVariable Long guideId) {
        return guideService.getGuideTree(guideId);
    }

    @GetMapping("/guides/{guideId}/summary")
    public GuideSummaryDTO getGuideSummary(
            @PathVariable Long guideId,
            @RequestParam(defaultValue = "standard") String mode) {
        return guideService.getGuideSummary(guideId, mode);
    }

    @PostMapping("/tasks/{taskId}/toggle")
    public AchievementTask toggleTask(@PathVariable Long taskId) {
        return guideService.toggleTaskCompleted(taskId);
    }
}
