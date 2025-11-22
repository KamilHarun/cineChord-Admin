package com.example.cinechord.Service.Impl;

import com.example.cinechord.Service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileSystemStorageService implements FileStorageService {

    private final Path root = Paths.get("uploads");

    public FileSystemStorageService() {
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new RuntimeException("Uploads qovluğu yaradıla bilmədi!");
        }
    }

    @Override
    public String save(MultipartFile file) {
        try {
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Files.copy(file.getInputStream(), this.root.resolve(fileName));
            return "/uploads/" + fileName;
        } catch (Exception e) {
            throw new RuntimeException("Fayl yazıla bilmədi: " + e.getMessage());
        }
    }

    @Override
    public Resource load(String filename) {
        try {
            Path file = root.resolve(filename);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("Fayl oxuna bilmir!");
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Xəta: " + e.getMessage());
        }
    }

    @Override
    public void delete(String filename) {
        try {
            Path file = root.resolve(filename);
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new RuntimeException("Silinmə xətası: " + e.getMessage());
        }
    }
}
