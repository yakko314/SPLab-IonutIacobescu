package com.example.gameguide.repository;

import com.example.gameguide.domain.AchievementTask;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AchievementTaskRepository extends JpaRepository<AchievementTask, Long> {
}
