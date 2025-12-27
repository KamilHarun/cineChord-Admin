package com.example.cinechord.API.adminAPI;

import com.example.cinechord.Dto.request.ServiceRequestDto;
import com.example.cinechord.Dto.response.ServiceResponseDto;
import com.example.cinechord.Service.ServicesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/services")
@RequiredArgsConstructor
public class AdminServiceController {

    private final ServicesService servicesService;

    @GetMapping("/getAll")
    public ResponseEntity<List<ServiceResponseDto>> getAllServices() {
        return ResponseEntity.ok(servicesService.getAllServicesForAdmin());
    }

    @PostMapping
    public ResponseEntity<ServiceResponseDto> createService(@ModelAttribute ServiceRequestDto request) {
        return new ResponseEntity<>(servicesService.createService(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServiceResponseDto> updateService(
            @PathVariable Long id,
            @ModelAttribute ServiceRequestDto request,
            @RequestParam(required = false, defaultValue = "false") boolean removeVideo) {
        return ResponseEntity.ok(servicesService.updateService(id, request, removeVideo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteService(@PathVariable Long id) {
        servicesService.deleteService(id);
        return ResponseEntity.noContent().build();
    }
}