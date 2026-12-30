
package com.trailblaze.backend.service.resume;

import com.trailblaze.backend.config.ResumeStorageProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

@Service
public class ResumeStorageService {

    private final Path storageDirectory;

    public ResumeStorageService(ResumeStorageProperties properties) {
        this.storageDirectory = Path.of(properties.location())
                .toAbsolutePath()
                .normalize();
    }

    public String store(MultipartFile file, String extension) throws IOException {
        Files.createDirectories(storageDirectory);

        String storageKey = UUID.randomUUID() + "." + extension;
        Path destination = resolveStoragePath(storageKey);

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, destination);
        }

        return storageKey;
    }

    public Path load(String storageKey) {
        Path path = resolveStoragePath(storageKey);

        if (!Files.isRegularFile(path)) {
            throw new IllegalStateException("Stored resume file not found");
        }

        return path;
    }

    public void delete(String storageKey) throws IOException {
        Files.deleteIfExists(resolveStoragePath(storageKey));
    }

    public boolean hasValidSignature(MultipartFile file, String extension)
            throws IOException {

        byte[] header = new byte[8];

        try (InputStream inputStream = file.getInputStream()) {
            int bytesRead = inputStream.read(header);

            if (bytesRead < 4) {
                return false;
            }

            return switch (extension.toLowerCase(Locale.ROOT)) {
                case "pdf" ->
                        header[0] == '%'
                        && header[1] == 'P'
                        && header[2] == 'D'
                        && header[3] == 'F'
                        && header[4] == '-';

                case "doc" ->
                        (header[0] & 0xFF) == 0xD0
                        && (header[1] & 0xFF) == 0xCF
                        && (header[2] & 0xFF) == 0x11
                        && (header[3] & 0xFF) == 0xE0;

                case "docx" ->
                        header[0] == 'P'
                        && header[1] == 'K'
                        && header[2] == 3
                        && header[3] == 4;

                default -> false;
            };
        }
    }

    private Path resolveStoragePath(String storageKey) {
        Path resolved = storageDirectory.resolve(storageKey).normalize();

        if (!resolved.getParent().equals(storageDirectory)) {
            throw new IllegalArgumentException("Invalid storage key");
        }

        return resolved;
    }
}
