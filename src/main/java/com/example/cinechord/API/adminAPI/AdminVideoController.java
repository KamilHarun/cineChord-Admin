package com.example.cinechord.API.adminAPI;

import com.example.cinechord.Entity.BackstageItem;
import com.example.cinechord.Entity.HomeSlide;
import com.example.cinechord.Entity.Work;
import com.example.cinechord.Enum.VideoStatus;
import com.example.cinechord.Repository.BackstageItemRepository;
import com.example.cinechord.Repository.HomeSlideRepository;
import com.example.cinechord.Repository.WorkRepository;
import com.example.cinechord.Service.R2Service;
import com.example.cinechord.Service.VideoProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Köhnə videolar üçün variantları əl ilə başlatmaq (bir dəfəlik) və xəta olanları təkrarlamaq.
 */
@RestController
@RequestMapping("/admin/videos")
@RequiredArgsConstructor
public class AdminVideoController {

    private final WorkRepository workRepository;
    private final VideoProducer videoProducer;
    private final R2Service r2Service;
    private final HomeSlideRepository homeSlideRepository;
    private final BackstageItemRepository backstageItemRepository;

    /** Tək iş üçün variantları yenidən hazırla. */
    @PostMapping("/{workId}/process")
    public ResponseEntity<Map<String, String>> process(@PathVariable Long workId) {
        Work work = workRepository.findById(workId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "İş tapılmadı"));
        if (!r2Service.isR2Url(work.getVideoUrl())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bu video R2-də deyil");
        }
        workRepository.updateVideoStatus(workId, VideoStatus.PENDING, null);
        videoProducer.send(workId);
        return ResponseEntity.accepted().body(Map.of("status", "PENDING"));
    }

    /** Variantı olmayan (NONE) və ya xəta verən (FAILED) bütün R2 videoları üçün başlat. */
    @PostMapping("/process-missing")
    public ResponseEntity<Map<String, Integer>> processMissing() {
        List<Work> list = workRepository.findByVideoStatusIn(List.of(VideoStatus.NONE, VideoStatus.FAILED));
        int count = 0;
        for (Work w : list) {
            if (!w.isActive() || !r2Service.isR2Url(w.getVideoUrl())) continue;
            workRepository.updateVideoStatus(w.getId(), VideoStatus.PENDING, null);
            videoProducer.send(w.getId());
            count++;
        }
        return ResponseEntity.accepted().body(Map.of("queued", count));
    }

    @PostMapping("/process-others")
    public ResponseEntity<Map<String, Object>> processOthers() {
        Set<String> keys = new LinkedHashSet<>();
        for (HomeSlide s : homeSlideRepository.findAllByOrderBySortOrderAsc()) {
            addKey(keys, s.getVideoKey());
        }
        for (BackstageItem b : backstageItemRepository.findAllByOrderBySortOrderAsc()) {
            addKey(keys, b.getVideoKey());
        }
        keys.forEach(videoProducer::sendVideoKey);
        return ResponseEntity.accepted().body(Map.of("queued", keys.size(), "keys", keys));
    }

    private void addKey(Set<String> keys, String key) {
        if (key != null && !key.isBlank()) keys.add(key);
    }
}
