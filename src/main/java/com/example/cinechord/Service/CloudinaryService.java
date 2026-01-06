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

    public Map uploadVideo(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Video faylı boş ola bilməz");
        }

        Map uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                "resource_type", "video",
                "folder", "cinechord/videos"
        ));

        log.info("Video Cloudinary-ə yükləndi: {}", uploadResult.get("secure_url"));
        return uploadResult;
    }

    /**
     * Image upload (with full result map)
     */
    public Map uploadImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Şəkil faylı boş ola bilməz");
        }

        Map uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                "resource_type", "image",
                "folder", "cinechord/images"
        ));

        log.info("Şəkil Cloudinary-ə yükləndi: {}", uploadResult.get("secure_url"));
        return uploadResult;
    }


    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return;
        }

        try {
            // URL-dən public_id çıxar
            String publicId = extractPublicIdFromUrl(fileUrl);

            // Resource type təyin et (video və ya image)
            String resourceType = fileUrl.contains("/video/") ? "video" : "image";

            Map result = cloudinary.uploader().destroy(publicId, ObjectUtils.asMap(
                    "resource_type", resourceType
            ));

            log.info("Fayl Cloudinary-dən silindi: {} (result: {})", publicId, result.get("result"));

        } catch (Exception e) {
            log.error("Cloudinary silinmə xətası: {}", e.getMessage());
            throw new RuntimeException("Fayl Cloudinary-dən silinə bilmədi: " + e.getMessage());
        }
    }

    private String extractPublicIdFromUrl(String url) {
        try {
            // Split URL by "/"
            String[] parts = url.split("/");

            int uploadIndex = -1;
            for (int i = 0; i < parts.length; i++) {
                if ("upload".equals(parts[i])) {
                    uploadIndex = i;
                    break;
                }
            }

            if (uploadIndex == -1 || uploadIndex + 2 >= parts.length) {
                throw new IllegalArgumentException("Invalid Cloudinary URL format");
            }

            // Get path after version (v1234567890)
            StringBuilder publicId = new StringBuilder();
            for (int i = uploadIndex + 2; i < parts.length; i++) {
                if (i > uploadIndex + 2) {
                    publicId.append("/");
                }
                publicId.append(parts[i]);
            }

            // Remove file extension
            String fullPath = publicId.toString();
            int lastDotIndex = fullPath.lastIndexOf('.');
            if (lastDotIndex > 0) {
                return fullPath.substring(0, lastDotIndex);
            }

            return fullPath;

        } catch (Exception e) {
            log.error("Public ID çıxarıla bilmədi: {}", url);
            throw new RuntimeException("Invalid Cloudinary URL: " + url);
        }
    }
}

