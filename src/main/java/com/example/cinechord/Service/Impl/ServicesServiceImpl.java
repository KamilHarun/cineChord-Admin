package com.example.cinechord.Service.Impl;

import com.example.cinechord.Config.ServiceMapper;
import com.example.cinechord.Dto.request.ServiceRequestDto;
import com.example.cinechord.Dto.response.ServiceResponseDto;
import com.example.cinechord.Entity.Service;
import com.example.cinechord.Exception.ServiceNotFoundException;
import com.example.cinechord.Repository.ServiceRepository;
import com.example.cinechord.Service.CloudinaryService;
import com.example.cinechord.Service.ServicesService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import static com.example.cinechord.Exception.ErrorMessage.SERVICE_NOT_FOUND_EXCEPTION;

@RequiredArgsConstructor
@Slf4j
@org.springframework.stereotype.Service
public class ServicesServiceImpl implements ServicesService {

    private final ServiceRepository serviceRepository;
    private final ServiceMapper serviceMapper;
    private final CloudinaryService cloudinaryService;

    @Override
    public List<ServiceResponseDto> getAllService(String lang) {

        boolean isAz = "az".equalsIgnoreCase(lang);

        return serviceRepository.findAll().stream()
                .map(service -> isAz
                        ? serviceMapper.toAzDto(service)
                        : serviceMapper.toEnDto(service))
                .toList();
    }

    public List<ServiceResponseDto> getAllServicesForAdmin() {

        List<Service> services = serviceRepository.findAll();

        return services.stream()
                .map(serviceMapper::toDto)
                .toList();

    }

    @Override
    @Transactional
    public ServiceResponseDto createService(ServiceRequestDto request) {
        Service entity = serviceMapper.toEntity(request);

        // Əgər fayl (MultipartFile) mövcuddursa və boş deyilsə:
        if (request.getVideoFile() != null && !request.getVideoFile().isEmpty()) {
            try {
                // Faylı yüklə və diskdəki yolu al
                String videoPath = cloudinaryService.uploadFile(request.getVideoFile());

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
    @Transactional
    public ServiceResponseDto updateService(Long id, ServiceRequestDto request, boolean removeVideo) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ServiceNotFoundException(SERVICE_NOT_FOUND_EXCEPTION));

        // 1. Digər sahələri yenilə
        serviceMapper.updateEntityFromRequest(request, service);

        // 2. Video silmək istəyirsə (Cloudinary-dən silmirik, sadəcə bazadan linki silirik)
        if (removeVideo) {
            service.setVideoUrl(null);
        }
        // 3. Yeni fayl varsa (Köhnə fayl Cloudinary-də qalır, yeni link yazılır)
        else if (request.getVideoFile() != null && !request.getVideoFile().isEmpty()) {
            try {
                String newVideoPath = cloudinaryService.uploadFile(request.getVideoFile());
                service.setVideoUrl(newVideoPath);
            } catch (Exception e) {
                log.error("Video yenilənərkən xəta: {}", e.getMessage());
            }
        }
        // 4. Əgər fayl yoxdursa, amma String kimi yeni link gəlibsə
        else if (request.getVideoUrl() != null && !request.getVideoUrl().isEmpty()) {
            service.setVideoUrl(request.getVideoUrl());
        }

        return serviceMapper.toDto(serviceRepository.save(service));
    }

    @Override
    @Transactional
    public void deleteService(Long id) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ServiceNotFoundException("Service not found"));
        serviceRepository.delete(service);
    }
}
