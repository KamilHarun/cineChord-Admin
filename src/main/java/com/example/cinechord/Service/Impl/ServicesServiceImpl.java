package com.example.cinechord.Service.Impl;

import com.example.cinechord.Config.ServiceMapper;
import com.example.cinechord.Dto.ServiceRequestDto;
import com.example.cinechord.Dto.ServiceResponseDto;
import com.example.cinechord.Entity.Service;
import com.example.cinechord.Exception.ServiceNotFoundException;
import com.example.cinechord.Repository.ServiceRepository;
import com.example.cinechord.Service.ServicesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.stream.Collectors;

import static com.example.cinechord.Exception.ErrorMessage.SERVICE_NOT_FOUND_EXCEPTION;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
@Slf4j
public class ServicesServiceImpl implements ServicesService {

    private final ServiceRepository serviceRepository;
    private final ServiceMapper serviceMapper;

    @Override
    public Page<ServiceResponseDto> getAllService(Pageable pageable) {
        Page<Service> allByIsActiveTrueOrderBySortOrderAsc =
                serviceRepository.findAllByIsActiveTrueOrderBySortOrderAsc(pageable);
        return allByIsActiveTrueOrderBySortOrderAsc.map(serviceMapper::toDto);
    }
     

    @Override
    public List<ServiceResponseDto> getAllServicesForAdmin() {
        List<Service> all = serviceRepository.findAll();
        return all.stream().map(serviceMapper::toDto).collect(Collectors.toList());

    }

    @Override
    public ServiceResponseDto createService(ServiceRequestDto request) {
        Service entity = serviceMapper.toEntity(request);
        return serviceMapper.toDto(serviceRepository.save(entity));
    }

    @Override
    public ServiceResponseDto updateService(Long id, ServiceRequestDto request) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ServiceNotFoundException(SERVICE_NOT_FOUND_EXCEPTION));
        serviceMapper.updateEntityFromRequest(request, service);
        return serviceMapper.toDto(serviceRepository.save(service));
    }

    @Override
    public void deleteService(Long id) {
        serviceRepository.deleteById(id);

    }
}
