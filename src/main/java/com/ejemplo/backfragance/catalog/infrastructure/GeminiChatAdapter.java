package com.ejemplo.backfragance.catalog.infrastructure;

import com.ejemplo.backfragance.catalog.ports.LlmClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class GeminiChatAdapter implements LlmClient {

    private final ChatModel chatModel;

    public GeminiChatAdapter(@Qualifier("textChatModel") ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public String generate(String prompt) {
        try {
            ChatResponse response = chatModel.call(new Prompt(prompt));

            if (response == null || response.getResult() == null) {
                throw new RuntimeException("El modelo LLM devolvió una respuesta vacía");
            }

            return response.getResult().getOutput().getText();

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Error inesperado al llamar al modelo LLM: " + e.getMessage(), e);
        }
    }
}