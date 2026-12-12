package com.example.cinechord.Service;

import com.example.cinechord.Entity.Work;
import com.example.cinechord.Enum.VideoStatus;
import com.example.cinechord.Repository.WorkRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * R2-yə yüklənmiş videodan 1080p / 720p / 480p / 360p variantlarını hazırlayır
 * və eyni qovluğa  ad_1080p.mp4, ad_720p.mp4 ...  adı ilə yükləyir.
 * Saytdakı quality.js bu faylları avtomatik tapır.
 *
 * Bu metodlar SİNXRONDUR: onları RabbitMQ consumer-i (VideoConsumer) çağırır.
 *  - process(workId)  : Works (status DB-yə yazılır)
 *  - processKey(key)  : HomeSlide, Backstage və s. (yalnız R2 açarı, status yoxdur)
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class VideoProcessingService {

    private final WorkRepository workRepository;
    private final R2Service r2Service;
    private final CacheManager cacheManager;

    @Value("${application.video.ffmpeg-path:ffmpeg}")
    private String ffmpegPath;

    @Value("${application.video.ffprobe-path:ffprobe}")
    private String ffprobePath;

    @Value("${application.video.timeout-minutes:20}")
    private long timeoutMinutes;

    /** hündürlük -> {video kbps, audio kbps} */
    private static final Map<Integer, int[]> PROFILE = Map.of(
            1080, new int[]{4500, 160},
            720, new int[]{2500, 128},
            480, new int[]{1200, 96},
            360, new int[]{700, 64}
    );

    // ===================== Works =====================

    public void process(Long workId) {
        Work work = workRepository.findById(workId).orElse(null);
        if (work == null) {
            log.warn("[video] iş tapılmadı, mesaj atlandı: work={}", workId);
            return;
        }

        String videoUrl = work.getVideoUrl();
        if (!r2Service.isR2Url(videoUrl)) {
            setStatus(workId, VideoStatus.NONE, null);
            return;
        }

        String key = r2Service.keyFromUrl(videoUrl);
        Path dir = null;
        setStatus(workId, VideoStatus.PROCESSING, null);
        log.info("[video] emal başladı: work={} key={}", workId, key);

        try {
            dir = Files.createTempDirectory("cc-video-");
            List<Integer> done = generateRenditions(key, dir, "work=" + workId);

            // Emal zamanı admin videonu dəyişibsə: köhnə variantları təmizlə, statusa toxunma
            Work current = workRepository.findById(workId).orElse(null);
            if (current == null || !Objects.equals(videoUrl, current.getVideoUrl())) {
                log.info("[video] work={} video dəyişib, nəticə atıldı", workId);
                r2Service.deleteRenditions(key);
                return;
            }

            String joined = done.stream().map(String::valueOf).collect(Collectors.joining(","));
            setStatus(workId, VideoStatus.READY, joined);
            log.info("[video] emal bitdi: work={} variantlar=[{}]", workId, joined);

        } catch (Exception e) {
            log.error("[video] emal xətası: work={}", workId, e);
            setStatus(workId, VideoStatus.FAILED, null);
        } finally {
            deleteRecursively(dir);
        }
    }

    // ===================== HomeSlide / Backstage (açarla) =====================

    public void processKey(String key) {
        if (key == null || key.isBlank()) {
            log.warn("[video] boş açar, mesaj atlandı");
            return;
        }

        Path dir = null;
        log.info("[video] emal başladı: key={}", key);
        try {
            dir = Files.createTempDirectory("cc-video-");
            List<Integer> done = generateRenditions(key, dir, "key=" + key);
            String joined = done.stream().map(String::valueOf).collect(Collectors.joining(","));
            log.info("[video] emal bitdi: key={} variantlar=[{}]", key, joined);
        } catch (Exception e) {
            // exception atmırıq: yoxsa RabbitMQ mesajı sonsuz təkrar göndərər
            log.error("[video] emal xətası: key={}", key, e);
        } finally {
            deleteRecursively(dir);
        }
    }

    // ===================== ortaq =====================

    /** Yükləyir, variantları hazırlayır, R2-yə yükləyir. Hazır olan hündürlükləri qaytarır. */
    private List<Integer> generateRenditions(String key, Path dir, String label) throws Exception {
        Path src = dir.resolve("source");
        r2Service.downloadToFile(key, src);

        int shortSide = probeShortSide(src);
        List<Integer> done = new ArrayList<>();

        for (int h : R2Service.RENDITION_HEIGHTS) {
            if (h > shortSide) continue;           // orijinaldan böyük variant yaratmırıq
            Path out = dir.resolve("out_" + h + "p.mp4");
            transcode(src, out, h, dir);
            r2Service.uploadFile(r2Service.renditionKey(key, h), out, "video/mp4");
            Files.deleteIfExists(out);
            done.add(h);
            log.info("[video] {} {}p hazırdır", label, h);
        }
        return done;
    }

    // ===================== ffprobe / ffmpeg =====================

    /** Videonun qısa tərəfi (landscape-də hündürlük, portrait-də en). 1080p, 720p adlandırması buna görədir. */
    private int probeShortSide(Path src) throws IOException, InterruptedException {
        List<String> cmd = List.of(ffprobePath, "-v", "error", "-select_streams", "v:0",
                "-show_entries", "stream=width,height", "-of", "csv=p=0", src.toString());
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
        if (!p.waitFor(60, TimeUnit.SECONDS) || p.exitValue() != 0) {
            throw new IOException("ffprobe xətası: " + out);
        }
        String[] parts = out.split("\\R")[0].split(",");
        try {
            return Math.min(Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()));
        } catch (Exception e) {
            throw new IOException("ffprobe cavabı oxunmadı: " + out);
        }
    }

    private void transcode(Path src, Path out, int h, Path workDir) throws IOException, InterruptedException {
        int[] prof = PROFILE.get(h);
        int vb = prof[0];
        int ab = prof[1];
        // qısa tərəfi h-ə endir (landscape və portrait üçün düzgün)
        String scale = "scale='if(gt(iw,ih),-2," + h + ")':'if(gt(iw,ih)," + h + ",-2)'";

        List<String> cmd = List.of(
                ffmpegPath, "-nostdin", "-y", "-loglevel", "error",
                "-i", src.toString(),
                "-vf", scale,
                "-c:v", "libx264", "-profile:v", "high", "-preset", "veryfast",
                "-b:v", vb + "k", "-maxrate", vb + "k", "-bufsize", (vb * 2) + "k",
                "-pix_fmt", "yuv420p", "-g", "48", "-keyint_min", "48",
                "-c:a", "aac", "-b:a", ab + "k", "-ac", "2",
                "-movflags", "+faststart",
                out.toString()
        );

        Path logFile = workDir.resolve("ffmpeg_" + h + ".log");
        ProcessBuilder pb = new ProcessBuilder(cmd).redirectErrorStream(true).redirectOutput(logFile.toFile());
        Process p = pb.start();
        boolean finished = p.waitFor(timeoutMinutes, TimeUnit.MINUTES);
        if (!finished) {
            p.destroyForcibly();
            throw new IOException("ffmpeg vaxtı bitdi (" + timeoutMinutes + " dəq), " + h + "p");
        }
        if (p.exitValue() != 0) {
            String tail = Files.exists(logFile) ? Files.readString(logFile, StandardCharsets.UTF_8) : "";
            if (tail.length() > 1500) tail = tail.substring(tail.length() - 1500);
            throw new IOException("ffmpeg xətası (" + h + "p): " + tail);
        }
    }

    // ===================== kömək =====================

    private void setStatus(Long id, VideoStatus status, String renditions) {
        try {
            workRepository.updateVideoStatus(id, status, renditions);
            Cache c = cacheManager.getCache("works");
            if (c != null) c.clear();
        } catch (Exception e) {
            log.error("[video] status yazılmadı: work={} status={}", id, status, e);
        }
    }

    private void deleteRecursively(Path dir) {
        if (dir == null) return;
        try (Stream<Path> walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (IOException ignored) { }
            });
        } catch (IOException e) {
            log.warn("[video] müvəqqəti qovluq silinmədi: {}", dir);
        }
    }
}