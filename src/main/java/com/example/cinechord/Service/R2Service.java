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
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class R2Service {

    private final S3Presigner resigned;

    @Value("${R2_BUCKET_NAME}")
    private String bucketName;

    @Value("${R2_PUBLIC_URL}")
    private String publicUrl;

    private final S3Presigner s3Presigner;
    private final S3Client s3Client;

    // ✅ VİDEO YÜKLƏMƏK ÜÇÜN LİNK YARATMA (Presigned URL)
    public String generateUploadUrl(String fileName, String contentType) {
        // Unikal ad yaratmaq vacibdir, yoxsa eyni adlı fayllar bir-birini silər
        String uniqueFileName = UUID.randomUUID() + "_" + fileName;

        PutObjectRequest objectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key("videos/" + uniqueFileName)
                .contentType(contentType)
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(30))
                .putObjectRequest(objectRequest)
                .build();

        return s3Presigner.presignPutObject(presignRequest).url().toString();
    }

    // ✅ VİDEO SİLMƏ FUNKSİYASI
    public void deleteVideo(String fileUrl) {
        try {
            // URL-dən key-i tapırıq (məs: videos/ad.mp4)
            String key = fileUrl.replace(publicUrl + "/", "");

            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            s3Client.deleteObject(deleteObjectRequest);
            log.info("R2-dən video silindi: {}", key);
        } catch (Exception e) {
            log.error("R2 silinmə xətası: {}", e.getMessage());
        }
    }
}