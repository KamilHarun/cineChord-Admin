package com.example.cinechord.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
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
    @Value("${application.r2.bucket-name}")
    private String bucketName;

    @Value("${application.r2.public-url}")
    private String publicUrl;

    private final S3Presigner s3Presigner;
    private final S3Client s3Client;
    public Map<String, String> generateUploadUrl(String fileName, String contentType) {

        String originalName = fileName.substring(
                fileName.lastIndexOf("/") + 1
        );

        String folder = "";

        if (fileName.contains("/")) {
            folder = fileName.substring(
                    0,
                    fileName.lastIndexOf("/") + 1
            );
        }

        String key = folder + UUID.randomUUID() + "_" + originalName;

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

    public void deleteVideo(String fileKey) {

        if (fileKey == null || fileKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "File key cannot be empty"
            );
        }

        String normalizedKey = fileKey.trim();

        // Absolute path
        if (normalizedKey.startsWith("/")
                || normalizedKey.contains("\\")
                || normalizedKey.contains("?")
                || normalizedKey.contains("#")
                || normalizedKey.contains("%")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid file key"
            );
        }

        String[] segments = normalizedKey.split("/", -1);

        for (String segment : segments) {
            if (segment.isBlank()
                    || segment.equals(".")
                    || segment.equals("..")) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid file key"
                );
            }
        }

        // Faylın son hissəsi UUID_filename formatı
        String fileName = segments[segments.length - 1];

        String uuidPrefixPattern =
                "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-"
                        + "[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-"
                        + "[0-9a-fA-F]{12}_.+$";

        if (!fileName.matches(uuidPrefixPattern)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid file key format"
            );
        }

        try {
            s3Client.deleteObject(
                    DeleteObjectRequest.builder()
                            .bucket(bucketName)
                            .key(normalizedKey)
                            .build()
            );

            log.info("R2 delete request completed for key: {}", normalizedKey);

        } catch (Exception e) {
            log.error("R2 file deletion failed for key: {}", normalizedKey, e);

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "File deletion failed"
            );
        }
    }
}