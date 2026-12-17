package com.example.cms.service;

import com.example.cms.model.MediaFile;
import com.example.cms.repo.MediaFileRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class StorageService {

    // extension -> required content type prefix. Whitelist only; SVG is excluded on purpose (can carry scripts).
    private static final Map<String, String> ALLOWED = Map.of(
            "jpg", "image/jpeg", "jpeg", "image/jpeg",
            "png", "image/png", "gif", "image/gif", "webp", "image/webp");

    private final MediaFileRepository repo;
    private final Path root;

    public StorageService(MediaFileRepository repo, @Value("${cms.upload-dir}") String dir) {
        this.repo = repo;
        this.root = Path.of(dir).toAbsolutePath().normalize();
    }

    @PostConstruct
    void init() throws IOException {
        Files.createDirectories(root);
    }

    public Path getRoot() {
        return root;
    }

    public MediaFile store(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Choose an image to upload.");
        }
        String original = file.getOriginalFilename() == null ? "image" : Path.of(file.getOriginalFilename()).getFileName().toString();
        int dot = original.lastIndexOf('.');
        String ext = dot < 0 ? "" : original.substring(dot + 1).toLowerCase(Locale.ROOT);
        String expectedType = ALLOWED.get(ext);
        if (expectedType == null) {
            throw new IllegalArgumentException("Only JPG, PNG, GIF and WEBP images are allowed.");
        }
        if (file.getContentType() == null || !file.getContentType().equalsIgnoreCase(expectedType)) {
            throw new IllegalArgumentException("The file type does not match its extension.");
        }

        String stored = UUID.randomUUID() + "." + ext;   // never trust the client-supplied name
        Path target = root.resolve(stored).normalize();
        if (!target.startsWith(root)) {
            throw new IllegalArgumentException("Invalid file name.");
        }
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }

        MediaFile m = new MediaFile();
        m.setOriginalName(original);
        m.setStoredName(stored);
        m.setContentType(file.getContentType());
        m.setSizeBytes(file.getSize());
        return repo.save(m);
    }

    public void delete(MediaFile m) throws IOException {
        Files.deleteIfExists(root.resolve(m.getStoredName()).normalize());
        repo.delete(m);
    }
}
