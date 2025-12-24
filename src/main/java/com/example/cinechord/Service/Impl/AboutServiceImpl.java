package com.example.cinechord.Service.Impl;

import com.example.cinechord.Config.AboutMapper;
import com.example.cinechord.Dto.request.AboutRequestDto;
import com.example.cinechord.Dto.response.AboutResponseDto;
import com.example.cinechord.Entity.About;
import com.example.cinechord.Repository.AboutRepository;
import com.example.cinechord.Service.AboutService;
import com.example.cinechord.Service.CloudinaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class AboutServiceImpl implements AboutService {

    private final AboutRepository aboutRepository;
    private final AboutMapper aboutMapper;
    private final CloudinaryService cloudinaryService;

    @Override
    public AboutResponseDto getAboutInfos(String lang) {
        About about = aboutRepository.findById(1L).orElseGet(() -> {
            About newAbout = new About();
            newAbout.setId(1L);
            newAbout.setMainTitle("OUR STORY");
            return newAbout;
        });

        if ("az".equalsIgnoreCase(lang))
            return aboutMapper.toAboutResponseDtoAz(about);
        return aboutMapper.toAboutResponseDto(about);
    }

    @Override
    public AboutResponseDto updateAboutPage(AboutRequestDto request, MultipartFile videoFile) {

        // 1. Entity-nin tapılması
        About about = aboutRepository.findById(1L)
                .orElseGet(() -> {
                    About newAbout = new About();
                    newAbout.setId(1L);
                    return newAbout;
                });

        // 2. Mətn Məlumatlarının Yenilənməsi
        aboutMapper.updateEntityFromDto(request, about);

        // 3. Fayl Məntiqinin İdarə Edilməsi
        if (videoFile != null && !videoFile.isEmpty()) {
            try {
                // Yeni faylı Cloudinary-ə yüklə
                String newVideoUrl = cloudinaryService.uploadFile(videoFile);

                // Sadəcə yeni URL-i set edirik. Köhnə URL avtomatik əvəz olunur.
                about.setVideoUrl(newVideoUrl);

            } catch (Exception e) {
                throw new RuntimeException("Video faylını saxlamaqda xəta: " + e.getMessage(), e);
            }
        }

        // 4. Bazada saxla və DTO-ya çevir
        About updatedAbout = aboutRepository.save(about);

        return aboutMapper.toAboutResponseDto(updatedAbout);
    }
}

