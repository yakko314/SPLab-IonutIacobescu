package com.example.gameguide.repository;

import com.example.gameguide.domain.GameGuide;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GameGuideRepository extends JpaRepository<GameGuide, Long> {

    List<GameGuide> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "chapters")
    Optional<GameGuide> findWithChaptersById(Long id);
}
