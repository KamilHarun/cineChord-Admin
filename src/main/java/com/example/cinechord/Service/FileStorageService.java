package com.example.cinechord.Service;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String save(MultipartFile file);       // Faylı yaddaşa yaz
    Resource load(String filename);        // Faylı oxu
    void delete(String filename);          // Faylı sil (Lazım olar)
}
