package com.agileoracles.leave_portal_app.service;

import com.agileoracles.leave_portal_app.exception.FileProcessingException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class TextExtractionService {

    public String extractText(MultipartFile file) {
        try {
            String content = new String(
                    file.getBytes(),
                    StandardCharsets.UTF_8
            ).trim();

            if (content.isBlank()) {
                throw new FileProcessingException(
                        "The uploaded text file does not contain readable content"
                );
            }

            return content;

        } catch (IOException exception) {
            throw new FileProcessingException(
                    "The application could not read the uploaded file",
                    exception
            );
        }
    }
}