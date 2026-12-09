package com.addon.eventplatform.storage;

import com.addon.eventplatform.common.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

/**
 * Stores uploads on the local filesystem under {@code app.storage.location}
 * (default: ./uploads). Files are served back publicly via the /uploads/**
 * resource handler configured in WebConfig.
 */
@Service
public class LocalStorageService implements StorageService {

    private static final String PUBLIC_PREFIX = "/uploads/";
    private static final Set<String> IMAGE_TYPES =
            Set.of("image/png", "image/jpeg", "image/jpg", "image/gif", "image/webp", "image/svg+xml");

    private final Path root;

    public LocalStorageService(@Value("${app.storage.location}") String storageLocation) {
        this.root = Paths.get(storageLocation).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new IllegalStateException("Could not create upload directory: " + root, e);
        }
    }

    @Override
    public String store(MultipartFile file, String subFolder) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }
        try {
            Path folder = root.resolve(subFolder).normalize();
            // Prevent path traversal: resolved folder must stay under root.
            if (!folder.startsWith(root)) {
                throw new BadRequestException("Invalid upload path");
            }
            Files.createDirectories(folder);

            String ext = getExtension(file.getOriginalFilename());
            String filename = UUID.randomUUID() + (ext.isEmpty() ? "" : "." + ext);
            Path target = folder.resolve(filename);

            try (var in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return PUBLIC_PREFIX + subFolder + "/" + filename;
        } catch (IOException e) {
            throw new BadRequestException("Failed to store file: " + e.getMessage());
        }
    }

    @Override
    public String storeImage(MultipartFile file, String subFolder) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Image file is empty");
        }
        String contentType = file.getContentType();
        if (contentType == null || !IMAGE_TYPES.contains(contentType.toLowerCase())) {
            throw new BadRequestException("Only image files are allowed (png, jpg, gif, webp, svg)");
        }
        return store(file, subFolder);
    }

    @Override
    public void delete(String publicUrl) {
        if (publicUrl == null || !publicUrl.startsWith(PUBLIC_PREFIX)) {
            return;
        }
        try {
            String relative = publicUrl.substring(PUBLIC_PREFIX.length());
            Path target = root.resolve(relative).normalize();
            if (target.startsWith(root)) {
                Files.deleteIfExists(target);
            }
        } catch (IOException ignored) {
            // Best-effort cleanup; a leftover file is not a user-facing error.
        }
    }

    private String getExtension(String originalName) {
        String ext = StringUtils.getFilenameExtension(originalName);
        return ext == null ? "" : ext.toLowerCase().replaceAll("[^a-z0-9]", "");
    }
}
