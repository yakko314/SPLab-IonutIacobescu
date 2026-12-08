package com.example.gameguide.summary;

import com.example.gameguide.domain.AchievementTask;
import com.example.gameguide.domain.BlockType;
import com.example.gameguide.domain.GameGuide;
import com.example.gameguide.domain.GuideChapter;
import com.example.gameguide.dto.GuideSummaryDTO;
import com.example.gameguide.strategy.CasualEstimateStrategy;
import com.example.gameguide.strategy.StandardEstimateStrategy;
import com.example.gameguide.visitor.SummaryVisitor;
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
class SummaryVisitorAndStrategyTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void strategiesAdjustRawMinutesAsExpected() {
        StandardEstimateStrategy standard = new StandardEstimateStrategy();
        CasualEstimateStrategy casual = new CasualEstimateStrategy();

        assertThat(standard.adjustMinutes(0)).isZero();
        assertThat(standard.adjustMinutes(48)).isEqualTo(48);

        assertThat(casual.adjustMinutes(0)).isZero();
        assertThat(casual.adjustMinutes(10)).isEqualTo(13);
        assertThat(casual.adjustMinutes(48)).isEqualTo(60);
    }

    @Test
    void summaryVisitorAggregatesTreeMetricsWarningsAndMaps() {
        GameGuide guide = new GameGuide("Hollow Knight", "PC");
        GuideChapter ch1 = new GuideChapter("Crossroads", 1);
        ch1.addTask(new AchievementTask("Map", BlockType.MAP_IMAGE, "/images/map1.png", 10, false, true));
        ch1.addTask(new AchievementTask("Warning", BlockType.MISSABLE_WARNING, "Do not banish Grimm before Fragile charms", 5, true, false));
        guide.addChapter(ch1);

        SummaryVisitor visitor = new SummaryVisitor();
        guide.accept(visitor);

        GuideSummaryDTO summary = visitor.toSummaryDTO("casual", new CasualEstimateStrategy());
        assertThat(summary.totalChapters()).isEqualTo(1);
        assertThat(summary.totalTasks()).isEqualTo(2);
        assertThat(summary.completedTasks()).isEqualTo(1);
        assertThat(summary.totalEstimatedMinutes()).isEqualTo(15);
        assertThat(summary.adjustedEstimatedMinutes()).isEqualTo(19);
        assertThat(summary.missableCount()).isEqualTo(1);
        assertThat(summary.missableWarnings())
                .containsExactly("[Crossroads] Warning: Do not banish Grimm before Fragile charms");
        assertThat(summary.mapImages()).containsExactly("/images/map1.png");
    }

    @Test
    void summaryEndpointAppliesStandardAndCasualStrategiesToSeededGuide() throws Exception {
        MvcResult listResult = mockMvc.perform(get("/api/guides"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode guides = objectMapper.readTree(listResult.getResponse().getContentAsString());
        long guideId = guides.get(0).get("id").asLong();

        mockMvc.perform(get("/api/guides/{guideId}/summary", guideId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("standard"))
                .andExpect(jsonPath("$.totalChapters").value(2))
                .andExpect(jsonPath("$.totalTasks").value(5))
                .andExpect(jsonPath("$.completedTasks").value(2))
                .andExpect(jsonPath("$.totalEstimatedMinutes").value(48))
                .andExpect(jsonPath("$.adjustedEstimatedMinutes").value(48))
                .andExpect(jsonPath("$.missableCount").value(1))
                .andExpect(jsonPath("$.missableWarnings.length()").value(1))
                .andExpect(jsonPath("$.mapImages[0]").value("/images/bob-omb-battlefield-map.svg"));

        mockMvc.perform(get("/api/guides/{guideId}/summary", guideId).param("mode", "casual"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("casual"))
                .andExpect(jsonPath("$.totalEstimatedMinutes").value(48))
                .andExpect(jsonPath("$.adjustedEstimatedMinutes").value(60));

        mockMvc.perform(get("/api/guides/{guideId}/summary", guideId).param("mode", "unknown"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/guides/99999/summary"))
                .andExpect(status().isNotFound());
    }
}
