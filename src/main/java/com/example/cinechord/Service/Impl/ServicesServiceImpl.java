package com.example.cinechord.Service.Impl;

import com.example.cinechord.Config.ServiceMapper;
import com.example.cinechord.Dto.ServiceRequestDto;
import com.example.cinechord.Dto.ServiceResponseDto;
import com.example.cinechord.Entity.Service;
import com.example.cinechord.Exception.ServiceNotFoundException;
import com.example.cinechord.Repository.ServiceRepository;
import com.example.cinechord.Service.FileStorageService;
import com.example.cinechord.Service.ServicesService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.stream.Collectors;

import static com.example.cinechord.Exception.ErrorMessage.SERVICE_NOT_FOUND_EXCEPTION;

@RequiredArgsConstructor
@Slf4j
@org.springframework.stereotype.Service
public class ServicesServiceImpl implements ServicesService {

    private final ServiceRepository serviceRepository;
    private final ServiceMapper serviceMapper;
    private final FileStorageService fileStorageService;

    @Override
    public Page<ServiceResponseDto> getAllService(Pageable pageable) {
        Page<Service> allByIsActiveTrueOrderBySortOrderAsc =
                serviceRepository.findAll(pageable);
        return allByIsActiveTrueOrderBySortOrderAsc.map(serviceMapper::toDto);
    }


    public List<ServiceResponseDto> getAllServicesForAdmin() {

        List<Service> services = serviceRepository.findAll();

        if (services == null) {
            services = List.of();
        }

        return services.stream()
                .map(serviceMapper::toDto)
                .toList();
    }

    @Override
    public ServiceResponseDto createService(ServiceRequestDto request) {
        Service entity = serviceMapper.toEntity(request);

        // Əgər fayl (MultipartFile) mövcuddursa və boş deyilsə:
        if (request.getVideoFile() != null && !request.getVideoFile().isEmpty()) {
            try {
                // Faylı yüklə və diskdəki yolu al
                String videoPath = fileStorageService.save(request.getVideoFile());

                // Entity-nin videoUrl sahəsinə diskdəki yolu yaz
                entity.setVideoUrl(videoPath);

            } catch (Exception e) {
                log.error("Xidmət video faylını yükləyərkən xəta: {}", e.getMessage());
                // Xəta olarsa, videoUrl boş qalacaq, lakin Entity saxlanacaq.
            }
        } else if (request.getVideoUrl() != null && !request.getVideoUrl().isEmpty()) {
            // Əgər fayl yoxdursa, ancaq String URL varsa (məsələn YouTube linki), onu yaz
            entity.setVideoUrl(request.getVideoUrl());
        }

        return serviceMapper.toDto(serviceRepository.save(entity));
    }

    @Override
    public ServiceResponseDto updateService(Long id, ServiceRequestDto request, boolean removeVideo) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ServiceNotFoundException(SERVICE_NOT_FOUND_EXCEPTION));

        // 1. Öncə digər sahələri mapper ilə yenilə (video URL-ə toxunmamalıdır)
        // Əgər mapper videoUrl-i null edirsə, bu nöqtədə service.getVideoUrl() köhnə dəyəri daşıyır.
        serviceMapper.updateEntityFromRequest(request, service);

        // 2. Video silmək istəyirsə (köhnə URL-i silir və null edir)
        if (removeVideo) {
            if (service.getVideoUrl() != null && !service.getVideoUrl().isEmpty()) {
                fileStorageService.delete(service.getVideoUrl());
                service.setVideoUrl(null);
            }
        }
        // 3. Yeni fayl varsa (köhnəni silir və yenisini yazır)
        else if (request.getVideoFile() != null && !request.getVideoFile().isEmpty()) {
            if (service.getVideoUrl() != null && !service.getVideoUrl().isEmpty()) {
                fileStorageService.delete(service.getVideoUrl());
            }
            String newVideoPath = fileStorageService.save(request.getVideoFile());
            service.setVideoUrl(newVideoPath); // Bu xətt həmişə ən sonda icra olunmalıdır.
        }

        // 4. Baza saxla
        return serviceMapper.toDto(serviceRepository.save(service));
    }

    @Override
    @Transactional
    public void deleteService(Long id) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ServiceNotFoundException("Service not found"));

        if (service.getVideoUrl() != null) {
            fileStorageService.delete(service.getVideoUrl());
        }

        serviceRepository.delete(service);
    }
}
