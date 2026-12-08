package com.example.gameguide.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AddNodesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createsGuideChapterAndTaskAcrossHierarchy() throws Exception {
        MvcResult guideResult = mockMvc.perform(post("/api/guides")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Elden Ring Platinum", "platform": "PS5"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Elden Ring Platinum"))
                .andExpect(jsonPath("$.platform").value("PS5"))
                .andReturn();

        JsonNode guideJson = objectMapper.readTree(guideResult.getResponse().getContentAsString());
        long guideId = guideJson.get("id").asLong();

        MvcResult chapterResult = mockMvc.perform(post("/api/guides/{guideId}/chapters", guideId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Limgrave", "orderIndex": 1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Limgrave"))
                .andExpect(jsonPath("$.orderIndex").value(1))
                .andReturn();

        JsonNode chapterJson = objectMapper.readTree(chapterResult.getResponse().getContentAsString());
        long chapterId = chapterJson.get("id").asLong();

        mockMvc.perform(post("/api/chapters/{chapterId}/tasks", chapterId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Bolt of Gransax",
                                  "blockType": "MISSABLE_WARNING",
                                  "content": "Pick up before defeating Maliketh",
                                  "estimatedMinutes": 15,
                                  "missable": true,
                                  "completed": false
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Bolt of Gransax"))
                .andExpect(jsonPath("$.blockType").value("MISSABLE_WARNING"))
                .andExpect(jsonPath("$.estimatedMinutes").value(15))
                .andExpect(jsonPath("$.missable").value(true))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @Test
    void returnsNotFoundForMissingParentAndBadRequestForInvalidPayloads() throws Exception {
        mockMvc.perform(post("/api/guides/99999/chapters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Orphan Chapter", "orderIndex": 1}
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/chapters/99999/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Orphan Task", "blockType": "HINT", "content": "Tip", "estimatedMinutes": 5}
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/guides")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": " ", "platform": "PC"}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/chapters/1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Bad Time", "blockType": "HINT", "estimatedMinutes": -5}
                                """))
                .andExpect(status().isBadRequest());
    }
}
