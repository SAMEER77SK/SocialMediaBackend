package com.example.social.media.fileManipulation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class FileStorageService {

    private final Path uploadPath;

    public FileStorageService(@Value("${file.upload-dir}") String uploadDir) throws IOException {
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
    }

    public String storeFile(MultipartFile file) {

        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        String sanitizedFileName = Paths.get(originalFileName).getFileName().toString();

        // Extra clean-up: remove leading "/uploads/" or "uploads/"
        if (sanitizedFileName.startsWith("uploads/")) {
            sanitizedFileName = sanitizedFileName.substring("uploads/".length());
        } else if (sanitizedFileName.startsWith("/uploads/")) {
            sanitizedFileName = sanitizedFileName.substring("/uploads/".length());
        }

        String fileName = "user_" + System.currentTimeMillis() + "_" + sanitizedFileName;
        Path targetLocation = this.uploadPath.resolve(fileName);

        try {
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        } catch (IOException e) {
            throw new RuntimeException("Could not store file " + fileName, e);
        }
    }


    // other methods
}

