package com.example.cinechord.Service;

import com.example.cinechord.Dto.request.ServiceRequestDto;
import com.example.cinechord.Dto.response.ServiceResponseDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ServicesService {
    List<ServiceResponseDto> getAllService(String lang);

    List<ServiceResponseDto> getAllServicesForAdmin();


    ServiceResponseDto createService(ServiceRequestDto request);

    ServiceResponseDto updateService(Long id, ServiceRequestDto request ,  boolean removeVideo);

    void deleteService(Long id);


}
