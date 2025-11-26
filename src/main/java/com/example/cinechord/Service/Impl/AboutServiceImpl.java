package com.example.cinechord.Service.Impl;

import com.example.cinechord.Config.AboutMapper;
import com.example.cinechord.Dto.AboutRequestDto;
import com.example.cinechord.Dto.AboutResponseDto;
import com.example.cinechord.Entity.About;
import com.example.cinechord.Repository.AboutRepository;
import com.example.cinechord.Repository.ServiceRepository;
import com.example.cinechord.Service.AboutService;
import com.example.cinechord.Service.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@RequiredArgsConstructor
@Slf4j
public class AboutServiceImpl implements AboutService {

    private final AboutRepository aboutRepository;
    private final AboutMapper aboutMapper;
    private final FileStorageService fileStorageService;
    @Override
        public AboutResponseDto getAboutInfos() {
        About about = aboutRepository.findById(1L).orElseGet(() -> {
            About newAbout = new About();
            newAbout.setId(1L);
            newAbout.setMainTitle("OUR STORY");
            return newAbout;
        });
        return aboutMapper.toAboutResponseDto(about);

    }

    @Override
    public AboutResponseDto updateAboutPage(AboutRequestDto request, MultipartFile videoFile) {

        // 1. Entity-nin tapılması (Əgər yoxdursa yaradılır - "Upsert" logic)
        About about = aboutRepository.findById(1L)
                .orElseGet(() -> {
                    About newAbout = new About();
                    newAbout.setId(1L);
                    return newAbout;
                });

        // 2. Fayl Məntiqinin İdarə Edilməsi (Daha təmiz və ayrılmış)
        if (videoFile != null && !videoFile.isEmpty()) {

            String oldVideoUrl = about.getVideoUrl();

            try {
                // Yeni faylı saxla və URL-i əldə et
                String newVideoUrl = fileStorageService.save(videoFile);
                about.setVideoUrl(newVideoUrl);

                // Köhnə faylı silmə məntiqi (Əgər varsa)
                if (oldVideoUrl != null && !oldVideoUrl.isEmpty()) {
                    fileStorageService.delete(oldVideoUrl);
                }

            } catch (Exception e) {
                // Fayl xətalarını spesifik bir RuntimeException kimi at
                // Bu, ControllerAdvice ilə tutula bilər
                throw new RuntimeException("Video faylını saxlamaqda xəta: " + e.getMessage(), e);
            }
        }

        // 3. Mətn Məlumatlarının Yenilənməsi
        // Mapper/ModelMapper-in bütün DTO sahələrini doğru şəkildə Entity-ə yazdığından əmin olun.
        aboutMapper.updateEntityFromDto(request, about);

        // 4. Bazada saxla və DTO-ya çevir
        About updatedAbout = aboutRepository.save(about);

        return aboutMapper.toAboutResponseDto(updatedAbout);
    }
}


