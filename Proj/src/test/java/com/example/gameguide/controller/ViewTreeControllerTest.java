package com.example.gameguide.controller;

import com.example.gameguide.repository.GameGuideRepository;
import com.example.gameguide.seed.GuideDataSeeder;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ViewTreeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private GameGuideRepository guideRepository;

    @Autowired
    private GuideDataSeeder guideDataSeeder;

    @Test
    void listsSeededSuperMario64GuideAndReturnsFullNestedTree() throws Exception {
        MvcResult listResult = mockMvc.perform(get("/api/guides"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Super Mario 64 - 120 Star Completionist Guide"))
                .andExpect(jsonPath("$[0].platform").value("Nintendo 64"))
                .andExpect(jsonPath("$[0].chapterCount").value(2))
                .andExpect(jsonPath("$[0].taskCount").value(5))
                .andExpect(jsonPath("$[0].estimatedMinutes").value(48))
                .andExpect(jsonPath("$[0].missableCount").value(1))
                .andReturn();

        JsonNode guides = objectMapper.readTree(listResult.getResponse().getContentAsString());
        long guideId = guides.get(0).get("id").asLong();

        mockMvc.perform(get("/api/guides/{guideId}", guideId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Super Mario 64 - 120 Star Completionist Guide"))
                .andExpect(jsonPath("$.chapters.length()").value(2))
                .andExpect(jsonPath("$.chapters[0].title").value("Course 1: Bob-omb Battlefield"))
                .andExpect(jsonPath("$.chapters[0].orderIndex").value(1))
                .andExpect(jsonPath("$.chapters[0].tasks.length()").value(3))
                .andExpect(jsonPath("$.chapters[0].tasks[0].blockType").value("TIME_ESTIMATE"))
                .andExpect(jsonPath("$.chapters[0].tasks[1].blockType").value("HINT"))
                .andExpect(jsonPath("$.chapters[0].tasks[2].blockType").value("MAP_IMAGE"))
                .andExpect(jsonPath("$.chapters[0].tasks[2].content").value("/images/bob-omb-battlefield-map.svg"))
                .andExpect(jsonPath("$.chapters[1].title").value("Peach's Castle Secret Stars"))
                .andExpect(jsonPath("$.chapters[1].orderIndex").value(2))
                .andExpect(jsonPath("$.chapters[1].tasks.length()").value(2))
                .andExpect(jsonPath("$.chapters[1].tasks[0].blockType").value("MISSABLE_WARNING"))
                .andExpect(jsonPath("$.chapters[1].tasks[0].missable").value(true))
                .andExpect(jsonPath("$.chapters[1].tasks[1].blockType").value("HINT"));
    }

    @Test
    void returnsNotFoundForMissingGuideAndSeederIsIdempotent() throws Exception {
        mockMvc.perform(get("/api/guides/99999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/images/bob-omb-battlefield-map.svg"))
                .andExpect(status().isOk());

        long countBefore = guideRepository.count();
        guideDataSeeder.run();
        assertThat(guideRepository.count()).isEqualTo(countBefore);
    }
}
