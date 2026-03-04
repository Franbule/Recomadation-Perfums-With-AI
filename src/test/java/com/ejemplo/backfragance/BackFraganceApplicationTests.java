package com.ejemplo.backfragance;

import org.junit.jupiter.api.Test;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class BackFraganceApplicationTests {

    @MockitoBean(name = "visionChatModel")
    private OpenAiChatModel visionChatModel;

    @MockitoBean(name = "textChatModel")
    private OpenAiChatModel textChatModel;

    @Test
    void contextLoads() {
        // Test pasa sin consumir la API
    }

}