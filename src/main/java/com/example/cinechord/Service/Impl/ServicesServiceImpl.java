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
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;
import java.util.Map;

import static com.example.cinechord.Exception.ErrorMessage.SERVICE_NOT_FOUND_EXCEPTION;

@RequiredArgsConstructor
@Slf4j
@org.springframework.stereotype.Service
public class ServicesServiceImpl implements ServicesService {

    private final ServiceRepository serviceRepository;
    private final ServiceMapper serviceMapper;

    @Override
    @Transactional
    @Cacheable(value = "services", key = "#lang == null ? 'en' : #lang.toLowerCase()")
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
    @CacheEvict(value = "services", allEntries = true)
    public ServiceResponseDto createService(ServiceRequestDto request) {

        Service entity = serviceMapper.toEntity(request);
        if (request.getVideoUrl() != null
                && !request.getVideoUrl().isBlank()) {

            entity.setVideoUrl(request.getVideoUrl());

            log.info(
                    "Service video URL saved: {}",
                    request.getVideoUrl()
            );
        }

        return serviceMapper.toDto(
                serviceRepository.save(entity)
        );
    }

    @Override
    @Transactional
    @CacheEvict(value = "services", allEntries = true)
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

        serviceMapper.updateEntityFromRequest(
                request,
                service
        );
        if (removeVideo) {

            service.setVideoUrl(null);

            log.info(
                    "Service video removed from database. Service ID: {}",
                    id
            );
        }
        else if (request.getVideoUrl() != null
                && !request.getVideoUrl().isBlank()) {

            service.setVideoUrl(request.getVideoUrl());

            log.info(
                    "Service video URL updated: {}",
                    request.getVideoUrl()
            );
        }

        return serviceMapper.toDto(
                serviceRepository.save(service)
        );
    }

    @Override
    @Transactional
    @CacheEvict(value = "services", allEntries = true)
    public void deleteService(Long id) {

        Service service = serviceRepository.findById(id)
                .orElseThrow(() ->
                        new ServiceNotFoundException(
                                "Service not found"
                        )
                );

        serviceRepository.delete(service);
    }
}