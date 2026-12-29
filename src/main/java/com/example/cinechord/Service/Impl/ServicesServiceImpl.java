package com.example.cinechord.Service.Impl;

import com.example.cinechord.Dto.request.ServiceRequestDto;
import com.example.cinechord.Dto.response.ServiceResponseDto;
import com.example.cinechord.Entity.Service;
import com.example.cinechord.Exception.ServiceNotFoundException;
import com.example.cinechord.Mapper.ServiceMapper;
import com.example.cinechord.Repository.ServiceRepository;
import com.example.cinechord.Service.ServicesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
// Spring-in öz @Transactional-ı: readOnly dəstəkləyir (jakarta versiyası dəstəkləmir)
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.example.cinechord.Enum.ErrorMessage.SERVICE_NOT_FOUND_EXCEPTION;

@RequiredArgsConstructor
@Slf4j
@org.springframework.stereotype.Service
public class ServicesServiceImpl implements ServicesService {

    // Sıralama sabit olmalıdır: ORDER BY olmayanda PostgreSQL redaktədən sonra
    // sətirləri fərqli sırada qaytarır və xidmətlər saytda yerini dəyişir.
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.ASC, "id");

    private final ServiceRepository serviceRepository;
    private final ServiceMapper serviceMapper;

    /**
     * Public siyahı.
     * Cache açarı yalnız iki dəyər ala bilər ("az" və "en"): əvvəl ?lang=istənilən_söz
     * hər dəfə yeni Redis açarı yaradırdı. Rus dili üçün ayrıca məzmun yoxdur,
     * ona görə "ru" da ingilis dilindəki nəticəni alır (əvvəlki davranışla eyni).
     */
    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "services",
            key = "(#lang != null && #lang.equalsIgnoreCase('az')) ? 'az' : 'en'")
    public List<ServiceResponseDto> getAllService(String lang) {

        boolean isAz = "az".equalsIgnoreCase(lang);

        return serviceRepository.findAll(DEFAULT_SORT).stream()
                .map(service -> isAz
                        ? serviceMapper.toAzDto(service)
                        : serviceMapper.toEnDto(service))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    // readOnly transaction: lazy kolleksiyalar (bullet/process) açıq transaction daxilində oxunur
    @Override
    @Transactional(readOnly = true)
    public List<ServiceResponseDto> getAllServicesForAdmin() {
        return serviceRepository.findAll(DEFAULT_SORT).stream()
                .map(serviceMapper::toDto)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @Override
    @Transactional
    @CacheEvict(value = "services", allEntries = true)
    public ServiceResponseDto createService(ServiceRequestDto request) {

        Service entity = serviceMapper.toEntity(request);

        if (hasText(request.getVideoUrl())) {
            entity.setVideoUrl(request.getVideoUrl().trim());
            log.info("Service video URL saved: {}", request.getVideoUrl());
        }

        return serviceMapper.toDto(serviceRepository.save(entity));
    }

    @Override
    @Transactional
    @CacheEvict(value = "services", allEntries = true)
    public ServiceResponseDto updateService(Long id, ServiceRequestDto request, boolean removeVideo) {

        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ServiceNotFoundException(SERVICE_NOT_FOUND_EXCEPTION));

        // Mapper formadan gələn boş videoUrl ("" və ya null) ilə mövcud videonu silə bilər.
        // Ona görə mövcud dəyəri əvvəlcədən saxlayıb mapperdən SONRA özümüz qaytarırıq.
        String currentVideo = service.getVideoUrl();

        serviceMapper.updateEntityFromRequest(request, service);

        service.setVideoUrl(currentVideo);

        if (removeVideo) {
            // yalnız istifadəçi açıq şəkildə "videonu sil" seçəndə
            service.setVideoUrl(null);
            log.info("Service video removed from database. Service ID: {}", id);
        } else if (hasText(request.getVideoUrl())) {
            service.setVideoUrl(request.getVideoUrl().trim());
            log.info("Service video URL updated. Service ID: {}", id);
        }

        return serviceMapper.toDto(serviceRepository.save(service));
    }

    @Override
    @Transactional
    @CacheEvict(value = "services", allEntries = true)
    public void deleteService(Long id) {

        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ServiceNotFoundException(SERVICE_NOT_FOUND_EXCEPTION));

        serviceRepository.delete(service);
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}