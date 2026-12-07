package com.example.gameguide.repository;

import com.example.gameguide.domain.GameGuide;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GameGuideRepository extends JpaRepository<GameGuide, Long> {

    @EntityGraph(attributePaths = "chapters")
    Optional<GameGuide> findWithChaptersById(Long id);
}
