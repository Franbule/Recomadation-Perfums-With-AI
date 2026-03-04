package com.ejemplo.backfragance.look.ports;

import org.springframework.web.multipart.MultipartFile;

public interface VisionClient {
    String analyze(MultipartFile image);
    String analyze(MultipartFile image, String prompt);
}
