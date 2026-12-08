package com.example.gameguide.ui;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StaticUiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void indexHtmlServesSinglePageUi() throws Exception {
        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("100% / Platinum Trophy Game Guide")))
                .andExpect(content().string(containsString("strategyMode")));
    }

    @Test
    void seededMapSvgIsAccessible() throws Exception {
        mockMvc.perform(get("/images/bob-omb-battlefield-map.svg"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<svg")));
    }
}
