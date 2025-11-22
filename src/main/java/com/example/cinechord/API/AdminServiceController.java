package com.example.cinechord.API;

import com.example.cinechord.Dto.ServiceRequestDto;
import com.example.cinechord.Dto.ServiceResponseDto;
import com.example.cinechord.Service.ServicesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/services")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminServiceController {

    private final ServicesService servicesService;

    @GetMapping
    public ResponseEntity<List<ServiceResponseDto>> getAllServices() {
        return ResponseEntity.ok(servicesService.getAllServicesForAdmin());
    }

    @PostMapping
    public ResponseEntity<ServiceResponseDto> createService(@RequestBody ServiceRequestDto request) {
        // Əgər xidmətdə də fayl upload varsa, @RequestBody yerinə @ModelAttribute istifadə et
        return new ResponseEntity<>(servicesService.createService(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServiceResponseDto> updateService(@PathVariable Long id, @RequestBody ServiceRequestDto request) {
        return ResponseEntity.ok(servicesService.updateService(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteService(@PathVariable Long id) {
        servicesService.deleteService(id);
        return ResponseEntity.noContent().build();
    }
}
