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
        ChatResponse response = chatModel.call(new Prompt(prompt));
        return response.getResult().getOutput().getText();
    }
}