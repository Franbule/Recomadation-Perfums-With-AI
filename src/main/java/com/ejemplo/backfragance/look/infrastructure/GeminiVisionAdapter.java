package com.ejemplo.backfragance.look.infrastructure;

import com.ejemplo.backfragance.look.ports.VisionClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Component
public class GeminiVisionAdapter implements VisionClient {

    private final ChatModel chatModel;

    public GeminiVisionAdapter(@Qualifier("visionChatModel") ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public String analyze(MultipartFile image) {
        return analyze(image, """
                Analyze the fashion style in this image. Describe:
                - The overall style (casual, formal, sporty, bohemian, etc.)
                - Colors and patterns
                - Types of clothing items visible
                - Overall mood/vibe
                """);
    }

    @Override
    public String analyze(MultipartFile image, String customPrompt) {
        try {
            byte[] imageBytes = image.getBytes();
            String mimeType = image.getContentType() != null
                    ? image.getContentType() : "image/jpeg";

            Media media = new Media(
                    MimeTypeUtils.parseMimeType(mimeType),
                    new org.springframework.core.io.ByteArrayResource(imageBytes)
            );

            UserMessage message = UserMessage.builder()
                    .text(customPrompt)
                    .media(media)
                    .build();

            ChatResponse response = chatModel.call(new Prompt(message));
            return response.getResult().getOutput().getText();

        } catch (IOException e) {
            throw new RuntimeException("Failed to process image", e);
        }
    }
}