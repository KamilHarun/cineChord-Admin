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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
// Spring-in öz @Transactional-ı (readOnly dəstəkləyir)
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AboutServiceImpl implements AboutService {

    private final AboutRepository aboutRepository;
    private final AboutMapper aboutMapper;
    private final CloudinaryService cloudinaryService;
    private final TeamMemberRepository teamMemberRepository;

    // Cache açarı yalnız az / ru / en ola bilər: əvvəl ?lang=istənilən_söz hər dəfə yeni Redis açarı yaradırdı
    private static final String LANG_KEY =
            "(#lang != null && #lang.equalsIgnoreCase('az')) ? 'az' : " +
                    "((#lang != null && #lang.equalsIgnoreCase('ru')) ? 'ru' : 'en')";

    @Override
    @Transactional
    @Cacheable(value = "about", key = "'info:' + (" + LANG_KEY + ")")
    public AboutResponseDto getAboutInfos(String lang) {
        // ID-yə bağlı qalmadan ilk tapılan məlumatı götürürük (yoxdursa ilk dəfə yaradılır)
        About about = aboutRepository.findFirstByOrderByIdAsc().orElseGet(() -> {
            About newAbout = new About();
            newAbout.setMainTitle("OUR STORY");
            return aboutRepository.save(newAbout);
        });

        if ("az".equalsIgnoreCase(lang)) return aboutMapper.toAboutResponseDtoAz(about);
        if ("ru".equalsIgnoreCase(lang)) return aboutMapper.toAboutResponseDtoRu(about);
        return aboutMapper.toAboutResponseDto(about);
    }

    @Override
    @Transactional
    @CacheEvict(value = "about", allEntries = true)
    public AboutResponseDto updateAboutPage(AboutRequestDto request, MultipartFile videoFile) {
        About about = aboutRepository.findFirstByOrderByIdAsc()
                .orElseGet(() -> aboutRepository.save(new About()));

        // Mətn sahələri, email, phone, whyMediaType (mapper null-ları ötürür, mövcud dəyər qalır)
        aboutMapper.updateEntityFromDto(request, about);

        // whyMediaUrl mapperdə ignore olunub: yalnız doldurulmuş ünvan qəbul edilir
        if (request.getWhyMediaUrl() != null && !request.getWhyMediaUrl().isBlank()) {
            about.setWhyMediaUrl(request.getWhyMediaUrl().trim());
        }

        // NOT: əvvəl whyMediaUrl dəyişəndə köhnə fayl R2-dən avtomatik silinirdi.
        // Lokal və prod eyni R2 bucket-dən istifadə etdiyi üçün lokal admin prod-un istifadə etdiyi
        // faylı silə bilərdi. Silmə götürüldü: köhnə fayl R2-də qalır (təhlükəsiz tərəf).

        // Hero video (Cloudinary): yalnız fayl göndərilibsə
        if (videoFile != null && !videoFile.isEmpty()) {
            try {
                about.setVideoUrl(cloudinaryService.uploadFile(videoFile));
            } catch (Exception e) {
                throw new RuntimeException("Cloudinary-yə yükləmədə xəta: " + e.getMessage(), e);
            }
        }

        About saved = aboutRepository.save(about);
        log.info("About səhifəsi yeniləndi.");
        return aboutMapper.toAboutResponseDto(saved);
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
        // null olanda əvvəl NullPointerException (500) atılırdı
        if (!"video".equals(whyMediaType) && !"image".equals(whyMediaType)) {
            throw new IllegalArgumentException("Media type must be 'video' or 'image'");
        }

        String oldUrl = about.getWhyMediaUrl();

        try {
            // Əvvəl yenisi yüklənir; yükləmə uğursuz olsa köhnə media toxunulmaz qalır
            Map<String, Object> uploadResult = "video".equals(whyMediaType)
                    ? cloudinaryService.uploadVideo(whyMediaFile)
                    : cloudinaryService.uploadImage(whyMediaFile);

            about.setWhyMediaUrl((String) uploadResult.get("url"));
            about.setWhyMediaType(whyMediaType);
            About saved = aboutRepository.save(about);
            log.info("Why CineChord media uploaded: {} ({})", saved.getWhyMediaUrl(), whyMediaType);

            // Köhnəni yalnız yeni uğurla saxlanandan sonra sil
            deleteFromCloudinaryQuietly(oldUrl);

            return aboutMapper.toAboutResponseDto(saved);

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

        String oldUrl = about.getWhyMediaUrl();
        if (oldUrl == null) return;

        // DB təmizlənir; fayl silinməsi uğursuz olsa belə səhifə düzgün işləyir
        about.setWhyMediaUrl(null);
        about.setWhyMediaType(null);
        aboutRepository.save(about);

        deleteFromCloudinaryQuietly(oldUrl);
        log.info("Why CineChord media deleted");
    }

    // ============================================
    //          TEAM MEMBERS OPERATIONS
    // ============================================

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "about", key = "'team:' + (" + LANG_KEY + ")")
    public List<TeamMemberResponseDto> getAllTeamMembers(String lang) {
        // About yoxdursa 500 yox, boş siyahı qaytarılır
        About about = aboutRepository.findFirstByOrderByIdAsc().orElse(null);
        if (about == null || about.getTeamMembers() == null) return List.of();

        List<TeamMember> members = about.getTeamMembers().stream()
                .sorted(Comparator.comparing(
                                (TeamMember m) -> m.getDisplayOrder() == null ? 0 : m.getDisplayOrder())
                        .thenComparing(TeamMember::getId))
                .collect(Collectors.toCollection(ArrayList::new));

        if ("az".equalsIgnoreCase(lang)) return aboutMapper.mapTeamMembersAz(members);
        if ("ru".equalsIgnoreCase(lang)) return aboutMapper.mapTeamMembersRu(members);
        return aboutMapper.mapTeamMembersEn(members);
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
            Map<String, Object> uploadResult = cloudinaryService.uploadImage(imageFile);
            teamMember.setImageUrl((String) uploadResult.get("url"));

            TeamMember saved = teamMemberRepository.save(teamMember);
            log.info("Team member added: {} (Order: {})", saved.getName(), saved.getDisplayOrder());
            return aboutMapper.toTeamMemberResponseDto(saved);

        } catch (IOException e) {
            log.error("Failed to upload team member image", e);
            throw new RuntimeException("Failed to upload image", e);
        }
    }

    @Override
    @Transactional
    @CacheEvict(value = "about", allEntries = true)
    public TeamMemberResponseDto updateMembers(TeamMemberRequestDto dto, MultipartFile imageFile, Long id) {
        TeamMember teamMember = teamMemberRepository.findById(id)
                .orElseThrow(() -> new TeamMemberNotFoundException(ErrorMessage.TEAM_MEMBER_NOT_FOUND_EXCEPTION));

        // Yalnız göndərilmiş sahələr dəyişir: əvvəl göndərilməyən sahə null yazıb məlumatı silirdi
        if (dto.getName() != null) teamMember.setName(dto.getName());
        if (dto.getNameAz() != null) teamMember.setNameAz(dto.getNameAz());
        if (dto.getNameRu() != null) teamMember.setNameRu(dto.getNameRu());
        if (dto.getRole() != null) teamMember.setRole(dto.getRole());
        if (dto.getRoleAz() != null) teamMember.setRoleAz(dto.getRoleAz());
        if (dto.getRoleRu() != null) teamMember.setRoleRu(dto.getRoleRu());
        if (dto.getBio() != null) teamMember.setBio(dto.getBio());
        if (dto.getBioAz() != null) teamMember.setBioAz(dto.getBioAz());
        if (dto.getBioRu() != null) teamMember.setBioRu(dto.getBioRu());
        if (dto.getDisplayOrder() != null) teamMember.setDisplayOrder(dto.getDisplayOrder());

        String oldImage = null;
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                // Əvvəl yenisi yüklənir, köhnə şəkil yalnız sonda silinir
                Map<String, Object> uploadResult = cloudinaryService.uploadImage(imageFile);
                oldImage = teamMember.getImageUrl();
                teamMember.setImageUrl((String) uploadResult.get("url"));
            } catch (IOException e) {
                log.error("Failed to upload team member image", e);
                throw new RuntimeException("Failed to upload image", e);
            }
        }

        TeamMember saved = teamMemberRepository.save(teamMember);
        deleteFromCloudinaryQuietly(oldImage);
        return aboutMapper.toTeamMemberResponseDto(saved);
    }

    @Override
    @Transactional
    @CacheEvict(value = "about", allEntries = true)
    public void deleteTeamMember(Long id) {
        TeamMember teamMember = teamMemberRepository.findById(id)
                .orElseThrow(() -> new TeamMemberNotFoundException(ErrorMessage.TEAM_MEMBER_NOT_FOUND_EXCEPTION));

        String image = teamMember.getImageUrl();
        teamMemberRepository.delete(teamMember);
        deleteFromCloudinaryQuietly(image);
        log.info("Team member deleted: {}", teamMember.getName());
    }

    /**
     * Yalnız Cloudinary ünvanları silinir. R2 ünvanı bu metoda düşsə toxunulmur
     * (əvvəl R2 ünvanı Cloudinary-dən silinməyə çalışılırdı). Xəta əsas əməliyyatı pozmur.
     */
    private void deleteFromCloudinaryQuietly(String url) {
        if (url == null || url.isBlank() || !url.contains("cloudinary.com")) return;
        try {
            cloudinaryService.deleteFile(url);
        } catch (Exception e) {
            log.warn("Cloudinary faylı silinmədi: {}", e.getMessage());
        }
    }
}