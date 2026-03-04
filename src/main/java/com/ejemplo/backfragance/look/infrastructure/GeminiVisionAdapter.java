package com.ejemplo.backfragance.look.infrastructure;

import com.ejemplo.backfragance.look.ports.VisionClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.model.Media;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class GeminiVisionAdapter implements VisionClient {

    private final ChatClient chatClient;

    public GeminiVisionAdapter(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @Override
    public String analyze(MultipartFile image) {
        return analyze(image, "Analiza esta imagen y describe detalladamente el estilo de vestimenta de la persona");
    }

    @Override
    public String analyze(MultipartFile image, String prompt) {
        try {
            // Convertir MultipartFile a bytes
            byte[] imageBytes = image.getBytes();

            // Crear recurso desde los bytes
            var imageResource = new ByteArrayResource(imageBytes);

            // Crear Media
            var media = new Media(MimeTypeUtils.IMAGE_JPEG, imageResource);

            // Crear mensaje con texto e imagen
            var userMessage = new UserMessage(prompt, media);

            // Llamar a OpenAI Vision
            return chatClient.prompt()
                    .messages(userMessage)
                    .call()
                    .content();

        } catch (IOException e) {
            throw new RuntimeException("Error al procesar la imagen: " + e.getMessage(), e);
        }
    }
}