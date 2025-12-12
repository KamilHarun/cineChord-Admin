package com.example.cinechord.Service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RequiredArgsConstructor
@Service
@Slf4j
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public String uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        try {
            Map uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                    "resource_type", "auto"
            ));

            String url = uploadResult.get("secure_url").toString();
            log.info("Fayl Cloudinary-ə uğurla yükləndi: {}", url);
            return url;

        } catch (IOException e) {
            log.error("Cloudinary yükləmə xətası: {}", e.getMessage());
            throw new RuntimeException("Fayl Cloudinary-ə yüklənə bilmədi: " + e.getMessage());
        }
    }
}
