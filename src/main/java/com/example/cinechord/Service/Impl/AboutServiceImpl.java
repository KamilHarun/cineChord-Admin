package com.example.cinechord.Service.Impl;

import com.example.cinechord.Mapper.AboutMapper;
import com.example.cinechord.Dto.request.AboutRequestDto;
import com.example.cinechord.Dto.request.TeamMemberRequestDto;
import com.example.cinechord.Dto.response.AboutResponseDto;
import com.example.cinechord.Dto.response.TeamMemberResponseDto;
import com.example.cinechord.Entity.About;
import com.example.cinechord.Entity.TeamMember;
import com.example.cinechord.Exception.AboutNotFoundException;
import com.example.cinechord.Enum.ErrorMessage;
import com.example.cinechord.Exception.TeamMemberNotFoundException;
import com.example.cinechord.Repository.AboutRepository;
import com.example.cinechord.Repository.TeamMemberRepository;
import com.example.cinechord.Service.AboutService;
import com.example.cinechord.Service.CloudinaryService;
import com.example.cinechord.Service.R2Service;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AboutServiceImpl implements AboutService {

    private final AboutRepository aboutRepository;
    private final AboutMapper aboutMapper;
    private final CloudinaryService cloudinaryService;
    private final TeamMemberRepository teamMemberRepository;
    private final R2Service r2Service;

    @Override
    @Transactional
    @Cacheable(value = "about",
            key = "'info:' + (#lang == null ? 'en' : #lang.toLowerCase())")
    public AboutResponseDto getAboutInfos(String lang) {
        // ID-yə bağlı qalmadan ilk tapılan məlumatı götürürük
        About about = aboutRepository.findFirstByOrderByIdAsc().orElseGet(() -> {
            About newAbout = new About();
            newAbout.setMainTitle("OUR STORY");
            return aboutRepository.save(newAbout);
        });

        if ("az".equalsIgnoreCase(lang)) {
            return aboutMapper.toAboutResponseDtoAz(about);
        }
        if ("ru".equalsIgnoreCase(lang)) {
            return aboutMapper.toAboutResponseDtoRu(about);
        }
        return aboutMapper.toAboutResponseDto(about);
    }

    @Override
    @Transactional
    @CacheEvict(value = "about", allEntries = true)
    public AboutResponseDto updateAboutPage(AboutRequestDto request, MultipartFile videoFile) {
        // 1. Mövcud About datasını tapırıq
        About about = aboutRepository.findFirstByOrderByIdAsc()
                .orElseGet(() -> {
                    About newAbout = new About();
                    return aboutRepository.save(newAbout);
                });

        // Köhnə R2 linkini yadda saxlayırıq (əgər yenisi ilə əvəz olunsa, köhnəni R2-dən silmək üçün)
        String oldWhyMediaUrl = about.getWhyMediaUrl();

        // 2. Mətn Məlumatlarının və Hazır Linklərin Yenilənməsi
        // Mapper request-dəki whyMediaUrl və whyMediaType sahələrini entity-yə köçürür
        aboutMapper.updateEntityFromDto(request, about);

        // 3. Əlavə Yoxlanış: Əgər Mapper bəzi sahələri ötürürsə, əllə set edirik
        if (request.getWhyMediaUrl() != null) {
            about.setWhyMediaUrl(request.getWhyMediaUrl());
        }
        if (request.getWhyMediaType() != null) {
            about.setWhyMediaType(request.getWhyMediaType());
        }

        // 4. R2 Təmizləmə: Əgər yeni link gəlibsə və köhnə R2 linkidirsə, köhnəni R2-dən sil
        if (oldWhyMediaUrl != null
                && request.getWhyMediaUrl() != null
                && !oldWhyMediaUrl.equals(request.getWhyMediaUrl())
                && oldWhyMediaUrl.contains("r2.dev")) {

            try {
                r2Service.deleteVideo(oldWhyMediaUrl);
            } catch (Exception e) {
                log.error("Köhnə R2 mediası silinərkən xəta: {}", e.getMessage());
            }
        }

        // 5. Hero Video (Cloudinary) Məntiqi - Əgər hələ də fayl göndərilirsə
        if (videoFile != null && !videoFile.isEmpty()) {
            try {
                String newVideoUrl = cloudinaryService.uploadFile(videoFile);
                about.setVideoUrl(newVideoUrl);
            } catch (Exception e) {
                throw new RuntimeException("Cloudinary-yə yükləmədə xəta: " + e.getMessage(), e);
            }
        }

        // 6.  saxla və DTO-ya çevir
        About updatedAbout = aboutRepository.save(about);

        log.info("About səhifəsi yeniləndi. R2 URL: {}", updatedAbout.getWhyMediaUrl());

        return aboutMapper.toAboutResponseDto(updatedAbout);
    }

    @Override
    @Transactional
    @CacheEvict(value = "about", allEntries = true)
    public AboutResponseDto updateWhyMedia(MultipartFile whyMediaFile, String whyMediaType) {
        About about = aboutRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new AboutNotFoundException(ErrorMessage.ABOUT_NOT_FOUND_EXCEPTION));

        if (whyMediaFile == null || whyMediaFile.isEmpty()) {
            throw new IllegalArgumentException("Media file is required");
        }

        if (!whyMediaType.equals("video") && !whyMediaType.equals("image")) {
            throw new IllegalArgumentException("Media type must be 'video' or 'image'");
        }

        try {
            // Delete old media
            if (about.getWhyMediaUrl() != null) {
                cloudinaryService.deleteFile(about.getWhyMediaUrl());
            }

            // Upload new media
            Map<String, Object> uploadResult;
            if ("video".equals(whyMediaType)) {
                uploadResult = cloudinaryService.uploadVideo(whyMediaFile);
            } else {
                uploadResult = cloudinaryService.uploadImage(whyMediaFile);
            }

            about.setWhyMediaUrl((String) uploadResult.get("url"));
            about.setWhyMediaType(whyMediaType);

            About savedAbout = aboutRepository.save(about);
            log.info("Why CineChord media uploaded: {} ({})", savedAbout.getWhyMediaUrl(), whyMediaType);

            return aboutMapper.toAboutResponseDto(savedAbout);

        } catch (IOException e) {
            log.error("Failed to upload Why CineChord media", e);
            throw new RuntimeException("Failed to upload media", e);
        }
    }

    @Override
    @Transactional
    @CacheEvict(value = "about", allEntries = true)
    public void deleteWhyMedia() {
        About about = aboutRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new AboutNotFoundException(ErrorMessage.ABOUT_NOT_FOUND_EXCEPTION));

        if (about.getWhyMediaUrl() != null) {
            try {
                cloudinaryService.deleteFile(about.getWhyMediaUrl());
                about.setWhyMediaUrl(null);
                about.setWhyMediaType(null);
                aboutRepository.save(about);
                log.info("Why CineChord media deleted successfully");
            } catch (Exception e) {
                log.error("Failed to delete Why CineChord media", e);
                throw new RuntimeException("Failed to delete media", e);
            }
        }
    }

    // ============================================
    //          TEAM MEMBERS OPERATIONS
    // ============================================

    @Override
    @Transactional
    @Cacheable(value = "about",
            key = "'team:' + (#lang == null ? 'en' : #lang.toLowerCase())")
    public List<TeamMemberResponseDto> getAllTeamMembers(String lang) {
        About about = aboutRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new AboutNotFoundException("About page data not found"));

        List<TeamMember> teamMembers = about.getTeamMembers();

        if ("az".equalsIgnoreCase(lang)) {
            return aboutMapper.mapTeamMembersAz(teamMembers);
        }
        if ("ru".equalsIgnoreCase(lang)) {
            return aboutMapper.mapTeamMembersRu(teamMembers);
        }
        return aboutMapper.mapTeamMembersEn(teamMembers);
    }

    @Override
    @Transactional
    @CacheEvict(value = "about", allEntries = true)
    public TeamMemberResponseDto addTeamMember(TeamMemberRequestDto dto, MultipartFile imageFile) {
        About about = aboutRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new AboutNotFoundException(ErrorMessage.ABOUT_NOT_FOUND_EXCEPTION));

        if (imageFile == null || imageFile.isEmpty()) {
            throw new IllegalArgumentException("Team member image is required");
        }

        TeamMember teamMember = TeamMember.builder()
                .name(dto.getName())
                .nameAz(dto.getNameAz())
                .nameRu(dto.getNameRu())
                .role(dto.getRole())
                .roleAz(dto.getRoleAz())
                .roleRu(dto.getRoleRu())
                .bio(dto.getBio())
                .bioAz(dto.getBioAz())
                .bioRu(dto.getBioRu())
                .displayOrder(dto.getDisplayOrder() != null ? dto.getDisplayOrder() : 0)
                .about(about)
                .build();

        try {
            // Upload image
            Map uploadResult = cloudinaryService.uploadImage(imageFile);
            teamMember.setImageUrl((String) uploadResult.get("url"));

            TeamMember savedMember = teamMemberRepository.save(teamMember);
            log.info("Team member added: {} (Order: {})", savedMember.getName(), savedMember.getDisplayOrder());

            return aboutMapper.toTeamMemberResponseDto(savedMember);

        } catch (IOException e) {
            log.error("Failed to upload team member image", e);
            throw new RuntimeException("Failed to upload image", e);
        }
    }

    @Override
    @Transactional
    @CacheEvict(value = "about" , allEntries = true)
   public TeamMemberResponseDto updateMembers(TeamMemberRequestDto teamMemberRequestDto, MultipartFile imageFile, Long id) {
        TeamMember teamMember = teamMemberRepository.findById(id)
                .orElseThrow(() -> new TeamMemberNotFoundException(ErrorMessage.TEAM_MEMBER_NOT_FOUND_EXCEPTION));

        // Update text fields
        teamMember.setName(teamMemberRequestDto.getName());
        teamMember.setNameAz(teamMemberRequestDto.getNameAz());
        teamMember.setNameRu(teamMemberRequestDto.getNameRu());
        teamMember.setRole(teamMemberRequestDto.getRole());
        teamMember.setRoleAz(teamMemberRequestDto.getRoleAz());
        teamMember.setRoleRu(teamMemberRequestDto.getRoleRu());
        teamMember.setBio(teamMemberRequestDto.getBio());
        teamMember.setBioAz(teamMemberRequestDto.getBioAz());
        teamMember.setBioRu(teamMemberRequestDto.getBioRu());

        if (teamMemberRequestDto.getDisplayOrder() != null) {
            teamMember.setDisplayOrder(teamMemberRequestDto.getDisplayOrder());
        }

        // Update image if provided
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                // Delete old image
                if (teamMember.getImageUrl() != null) {
                    cloudinaryService.deleteFile(teamMember.getImageUrl());
                }

                // Upload new image
                Map<String, Object> uploadResult = cloudinaryService.uploadImage(imageFile);
                teamMember.setImageUrl((String) uploadResult.get("url"));

                log.info("Team member image updated: {}", teamMember.getName());
            } catch (IOException e) {
                log.error("Failed to upload team member image", e);
                throw new RuntimeException("Failed to upload image", e);
            }
        }

        TeamMember savedMember = teamMemberRepository.save(teamMember);
        return aboutMapper.toTeamMemberResponseDto(savedMember);
    }

    @Override
    @Transactional
    @CacheEvict(value = "about" , allEntries = true)
    public void deleteTeamMember(Long id) {
        TeamMember teamMember = teamMemberRepository.findById(id)
                .orElseThrow(() -> new TeamMemberNotFoundException(ErrorMessage.TEAM_MEMBER_NOT_FOUND_EXCEPTION));

        // Delete image from Cloudinary
        if (teamMember.getImageUrl() != null) {
            try {
                cloudinaryService.deleteFile(teamMember.getImageUrl());
                log.info("Team member image deleted from Cloudinary");
            } catch (Exception e) {
                log.warn("Failed to delete team member image from Cloudinary", e);
            }
        }

        teamMemberRepository.delete(teamMember);
        log.info("Team member deleted: {}", teamMember.getName());
    }
}


