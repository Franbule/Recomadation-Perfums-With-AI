package com.ejemplo.backfragance.look.api;

import com.ejemplo.backfragance.api.GenerateLookApi;
import com.ejemplo.backfragance.api.GeneratePlanApi;
import com.ejemplo.backfragance.look.application.LookAgent;
import com.ejemplo.backfragance.model.LookResponse;
import com.ejemplo.backfragance.model.ValidationError;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
public class GenerateLookController implements GenerateLookApi {

    private final LookAgent lookAgent;

    public GenerateLookController(LookAgent lookAgent) {
        this.lookAgent = lookAgent;
    }

    @Override
    public ResponseEntity generateLook(MultipartFile foto) {

        // Validar formato
        String contentType = foto.getContentType();
        if (contentType == null ||
                !List.of("image/jpeg", "image/jpg", "image/png").contains(contentType)) {

            return ResponseEntity.unprocessableEntity().body(
                    new ValidationError(422, "Formato de imagen no válido", "foto")
                            .detail("Solo se aceptan imágenes en formato jpg, jpeg o png")
            );
        }

        // Validar peso — 5MB en bytes
        if (foto.getSize() > 5 * 1024 * 1024) {

            return ResponseEntity.unprocessableEntity().body(
                    new ValidationError(422, "La imagen supera el tamaño máximo permitido", "foto")
                            .detail("El tamaño máximo permitido es 5MB")
            );
        }

        LookResponse lookResponse = lookAgent.analyzeImage(foto);
        return ResponseEntity.ok(lookResponse);
    }
}
