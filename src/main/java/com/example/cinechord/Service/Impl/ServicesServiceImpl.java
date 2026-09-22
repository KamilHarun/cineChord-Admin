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
import java.util.Map;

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

        // ==============================
        // VIDEO UPLOAD
        // ==============================
        if (request.getVideoFile() != null && !request.getVideoFile().isEmpty()) {

            try {
                log.info("Service video upload started: {}",
                        request.getVideoFile().getOriginalFilename());

                Map uploadResult =
                        cloudinaryService.uploadVideo(request.getVideoFile());

                String videoPath = (String) uploadResult.get("secure_url");

                log.info("Service video uploaded successfully: {}", videoPath);

                entity.setVideoUrl(videoPath);

            } catch (Exception e) {

                log.error("Service video upload failed", e);

                throw new RuntimeException(
                        "Service video upload failed: " + e.getMessage(),
                        e
                );
            }

        } else if (request.getVideoUrl() != null
                && !request.getVideoUrl().isEmpty()) {

            entity.setVideoUrl(request.getVideoUrl());
        }

        return serviceMapper.toDto(
                serviceRepository.save(entity)
        );
    }

    @Override
    @Transactional
    public ServiceResponseDto updateService(
            Long id,
            ServiceRequestDto request,
            boolean removeVideo) {

        Service service = serviceRepository.findById(id)
                .orElseThrow(() ->
                        new ServiceNotFoundException(
                                SERVICE_NOT_FOUND_EXCEPTION
                        )
                );

        serviceMapper.updateEntityFromRequest(request, service);

        // ==============================
        // REMOVE VIDEO
        // ==============================
        if (removeVideo) {

            service.setVideoUrl(null);

        }

        // ==============================
        // NEW VIDEO UPLOAD
        // ==============================
        else if (request.getVideoFile() != null
                && !request.getVideoFile().isEmpty()) {

            try {
                log.info("Service video update started: {}",
                        request.getVideoFile().getOriginalFilename());

                Map uploadResult =
                        cloudinaryService.uploadVideo(request.getVideoFile());

                String newVideoPath =
                        (String) uploadResult.get("secure_url");

                log.info("Service video updated successfully: {}",
                        newVideoPath);

                service.setVideoUrl(newVideoPath);

            } catch (Exception e) {

                log.error("Service video update failed", e);

                throw new RuntimeException(
                        "Service video update failed: " + e.getMessage(),
                        e
                );
            }
        }

        // ==============================
        // VIDEO URL
        // ==============================
        else if (request.getVideoUrl() != null
                && !request.getVideoUrl().isEmpty()) {

            service.setVideoUrl(request.getVideoUrl());
        }

        return serviceMapper.toDto(
                serviceRepository.save(service)
        );
    }


    @Override
    @Transactional
    public void deleteService(Long id) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ServiceNotFoundException("Service not found"));
        serviceRepository.delete(service);
    }


}
