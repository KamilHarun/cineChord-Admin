package com.example.cinechord.API;

import com.example.cinechord.Dto.WorkRequestDto;
import com.example.cinechord.Dto.WorkResponseDto;
import com.example.cinechord.Service.WorkService;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

@RequestMapping("/admin/works")
@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
public class AdminWorkController {
    private final WorkService workService;

    @GetMapping("/getAllWorks")
    public ResponseEntity<Page<WorkResponseDto>> getAllWorks(
            @PageableDefault(size = 9 , sort = "sortOrder") Pageable pageable){
        return new ResponseEntity<>(workService.getAllAdminWorks(pageable) ,OK);
    }

    @GetMapping("/findById/{id}")
    public ResponseEntity<WorkResponseDto> findById(@PathVariable Long id){
        return new ResponseEntity<>(workService.findById(id) , OK);

    }

    @PostMapping("/createWork")
    public ResponseEntity<WorkResponseDto> createWork(
            @ModelAttribute @Valid WorkRequestDto request,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam(value = "previewVideoFile", required = false) MultipartFile previewVideoFile
    ) {
        return new ResponseEntity<>(workService.createWork(request, imageFile, previewVideoFile), HttpStatus.CREATED);
    }

    // İşi Yenilə (Update)
    @PutMapping("/{id}")
    public ResponseEntity<WorkResponseDto> updateWork(
            @PathVariable Long id,
            // DTO üçün:
            @ModelAttribute WorkRequestDto request, // Qeyd: Bəzi Spring versiyalarında @RequestPart daha yaxşı işləyir.

            // Fayllar üçün:
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestPart(value = "previewVideoFile", required = false) MultipartFile previewVideoFile
    ) {
        return ResponseEntity.ok(workService.updateWork(id, request, imageFile, previewVideoFile));
    }

    @DeleteMapping("/deleteWork/{id}")
    public ResponseEntity<WorkResponseDto> deleteWork(@PathVariable Long id){
        workService.deleteWork(id);
        return ResponseEntity.noContent().build();
    }



}
