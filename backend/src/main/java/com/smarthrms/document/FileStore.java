package com.smarthrms.document;

import com.smarthrms.common.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;

@Service
public class FileStore {
    private static final Set<String> ALLOWED = Set.of(
            "pdf", "png", "jpg", "jpeg", "gif", "webp", "txt", "csv", "doc", "docx", "xls", "xlsx", "ppt", "pptx"
    );
    private final Path root;

    public FileStore(@Value("${smarthrms.upload-dir}") String uploadDir) throws IOException {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.root);
    }

    public Stored save(String companyId, String folder, String id, MultipartFile file) {
        if (file == null || file.isEmpty()) throw ApiException.badRequest("Choose a file to upload.");
        String original = file.getOriginalFilename() == null ? "file" : Path.of(file.getOriginalFilename()).getFileName().toString();
        String ext = extension(original);
        if (!ALLOWED.contains(ext)) throw ApiException.badRequest("That file type is not allowed.");
        if (file.getSize() > 25L * 1024 * 1024) throw ApiException.badRequest("Files must be 25 MB or smaller.");
        try {
            Path dir = root.resolve(companyId).resolve(folder).normalize();
            if (!dir.startsWith(root)) throw ApiException.badRequest("Invalid upload path.");
            Files.createDirectories(dir);
            Path target = dir.resolve(id + "." + ext);
            file.transferTo(target);
            return new Stored(original, file.getContentType(), file.getSize(), root.relativize(target).toString().replace('\\', '/'));
        } catch (IOException e) {
            throw ApiException.badRequest("The file could not be saved.");
        }
    }

    public Path resolve(String storagePath) {
        Path path = root.resolve(storagePath).normalize();
        if (!path.startsWith(root) || !Files.exists(path)) throw ApiException.notFound("File not found.");
        return path;
    }

    public void delete(String storagePath) {
        try {
            Path path = root.resolve(storagePath).normalize();
            if (path.startsWith(root)) Files.deleteIfExists(path);
        } catch (IOException ignored) {
        }
    }

    private String extension(String name) {
        int i = name.lastIndexOf('.');
        return i < 0 ? "" : name.substring(i + 1).toLowerCase(Locale.ROOT);
    }

    public record Stored(String name, String contentType, long size, String path) {}
}
