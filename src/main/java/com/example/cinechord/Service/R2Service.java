package com.example.cinechord.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class R2Service {
    @Value("${R2_BUCKET_NAME}")
    private String bucketName;

    @Value("${R2_PUBLIC_URL}")
    private String publicUrl;

    private final S3Presigner s3Presigner; // Yalnız bir dənə saxla
    private final S3Client s3Client;

    public Map<String, String> generateUploadUrl(String fileName, String contentType) {
        String uniqueFileName = UUID.randomUUID() + "_" + fileName;

        // ✅ DÜZGÜN: fileName özü qovluğu göstərir (videos/, hover/, about/)
        // Əgər heç bir qovluq yoxdursa, "videos/" default olaraq əlavə edilir
        String key;
        if (fileName.contains("/")) {
            // fileName-də artıq qovluq var (məs: "hover/xxx.jpg" və ya "videos/xxx.mp4")
            key = uniqueFileName;
        } else {
            // fileName-də qovluq yoxdur, default olaraq "videos/" əlavə et
            key = "videos/" + uniqueFileName;
        }

        PutObjectRequest objectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(contentType)
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(30))
                .putObjectRequest(objectRequest)
                .build();

        String uploadUrl = s3Presigner
                .presignPutObject(presignRequest)
                .url()
                .toString();

        Map<String, String> result = new HashMap<>();
        result.put("uploadUrl", uploadUrl);
        result.put("fileKey", key);
        return result;
    }

    public void deleteVideo(String fileUrl) {
        if (fileUrl == null || !fileUrl.contains("r2.dev")) return; // R2 deyilsə toxunma
        try {
            String key = fileUrl.replace(publicUrl + "/", "");
            s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucketName).key(key).build());
            log.info("R2-dən video silindi: {}", key);
        } catch (Exception e) {
            log.error("R2 silinmə xətası: {}", e.getMessage());
        }
    }
}