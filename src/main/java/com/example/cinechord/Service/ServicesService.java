package com.example.cinechord.Service;

import com.example.cinechord.Dto.ServiceRequestDto;
import com.example.cinechord.Dto.ServiceResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ServicesService {
    Page<ServiceResponseDto> getAllService(Pageable pageable);

    List<ServiceResponseDto> getAllServicesForAdmin();


    ServiceResponseDto createService(ServiceRequestDto request);

    ServiceResponseDto updateService(Long id, ServiceRequestDto request ,  boolean removeVideo);

    void deleteService(Long id);


}
