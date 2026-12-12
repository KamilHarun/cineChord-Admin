package com.example.cinechord.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class R2Service {

    /** Yaradılan keyfiyyət variantları (frontend quality.js ilə eyni adlandırma: ad_720p.mp4) */
    public static final int[] RENDITION_HEIGHTS = {1080, 720, 480, 360};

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

    // ===================== URL <-> KEY =====================

    private String publicPrefix() {
        if (publicUrl == null) return "";
        String p = publicUrl.trim();
        while (p.endsWith("/")) p = p.substring(0, p.length() - 1);
        return p;
    }

    private static String stripScheme(String s) {
        if (s.startsWith("https://")) return s.substring(8);
        if (s.startsWith("http://")) return s.substring(7);
        return s;
    }

    /** Link bizim R2 public URL-ə aiddirmi? (http/https fərqi nəzərə alınmır) */
    public boolean isR2Url(String urlOrKey) {
        if (urlOrKey == null || urlOrKey.isBlank()) return false;
        String prefix = stripScheme(publicPrefix());
        return !prefix.isEmpty() && stripScheme(urlOrKey.trim()).startsWith(prefix + "/");
    }

    /** https://pub-xxx.r2.dev/videos/UUID_ad.mp4  ->  videos/UUID_ad.mp4  (artıq key verilibsə olduğu kimi qaytarır) */
    public String keyFromUrl(String urlOrKey) {
        if (urlOrKey == null) return null;
        String s = urlOrKey.trim();
        if (isR2Url(s)) {
            s = stripScheme(s).substring(stripScheme(publicPrefix()).length() + 1);
        }
        int q = s.indexOf('?');
        if (q >= 0) s = s.substring(0, q);
        int h = s.indexOf('#');
        if (h >= 0) s = s.substring(0, h);
        // "+" hərfini qoruyaraq %20 kimi kodları aç
        return URLDecoder.decode(s.replace("+", "%2B"), StandardCharsets.UTF_8);
    }

    /** videos/UUID_ad.mp4 + 720  ->  videos/UUID_ad_720p.mp4 */
    public String renditionKey(String key, int height) {
        int slash = key.lastIndexOf('/');
        int dot = key.lastIndexOf('.');
        String base = dot > slash ? key.substring(0, dot) : key;
        return base + "_" + height + "p.mp4";
    }

    // ===================== YÜKLƏ / ENDİR =====================

    /** R2-dən faylı diskə endirir (hədəf fayl əvvəlcədən mövcud olmamalıdır). */
    public void downloadToFile(String key, Path target) {
        s3Client.getObject(
                GetObjectRequest.builder().bucket(bucketName).key(key).build(),
                ResponseTransformer.toFile(target)
        );
    }

    /** Diskdəki faylı R2-yə yükləyir. */
    public void uploadFile(String key, Path file, String contentType) {
        PutObjectRequest req = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(contentType)
                .cacheControl("public, max-age=31536000, immutable")
                .build();
        s3Client.putObject(req, RequestBody.fromFile(file));
    }

    // ===================== SİL =====================

    /** Orijinal videonu və onun bütün keyfiyyət variantlarını silir. */
    public void deleteVideoAndRenditions(String urlOrKey) {
        String key = keyFromUrl(urlOrKey);
        deleteVideo(key);
        deleteRenditions(key);
    }

    /** Yalnız variantları silir (olmayanlar xəta vermir). */
    public void deleteRenditions(String key) {
        for (int h : RENDITION_HEIGHTS) {
            String rk = renditionKey(key, h);
            try {
                s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucketName).key(rk).build());
            } catch (Exception e) {
                log.warn("R2 rendition delete failed for key: {}", rk, e);
            }
        }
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