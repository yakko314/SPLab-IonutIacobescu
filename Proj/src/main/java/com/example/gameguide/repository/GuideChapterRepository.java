package com.example.gameguide.repository;

import com.example.gameguide.domain.GuideChapter;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GuideChapterRepository extends JpaRepository<GuideChapter, Long> {

    @EntityGraph(attributePaths = "tasks")
    List<GuideChapter> findWithTasksByGuideIdOrderByOrderIndexAscIdAsc(Long guideId);
}
