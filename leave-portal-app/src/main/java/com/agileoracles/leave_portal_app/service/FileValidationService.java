package com.agileoracles.leave_portal_app.service;

import com.agileoracles.leave_portal_app.exception.InvalidFileException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;
import java.util.Set;

@Service
public class FileValidationService {

    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of("txt");

    public void validate(MultipartFile file) {
        if (file == null) {
            throw new InvalidFileException("A leave request file is required");
        }

        if (file.isEmpty()) {
            throw new InvalidFileException("The uploaded file is empty");
        }

        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null || originalFilename.isBlank()) {
            throw new InvalidFileException("The uploaded file must have a valid name");
        }

        String extension = getExtension(originalFilename);

        if (!SUPPORTED_EXTENSIONS.contains(extension)) {
            throw new InvalidFileException(
                    "Unsupported file type. Only .txt files are currently supported"
            );
        }

        String contentType = file.getContentType();

        if (contentType != null
                && !contentType.equalsIgnoreCase("text/plain")
                && !contentType.equalsIgnoreCase("application/octet-stream")) {
            throw new InvalidFileException(
                    "Invalid content type. The uploaded file must be a text file"
            );
        }
    }

    private String getExtension(String filename) {
        int lastDotPosition = filename.lastIndexOf('.');

        if (lastDotPosition < 0 || lastDotPosition == filename.length() - 1) {
            return "";
        }

        return filename.substring(lastDotPosition + 1)
                .toLowerCase(Locale.ROOT);
    }
}