package com.example.cinechord.API.adminAPI;

import com.example.cinechord.Dto.request.*;
import com.example.cinechord.Dto.response.HomeSlideResponseDto;
import com.example.cinechord.Dto.response.UploadUrlResponseDto;
import com.example.cinechord.Service.HomeSlideService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.data.redis.stream.Task.State.CREATED;

@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/home-slides")
public class AdminHomeSlideController {


    private final HomeSlideService homeSlideService;

    @PostMapping("/upload-url")
    @Operation(summary = "Generate R2 presigned upload URL for home slide")
    public ResponseEntity<UploadUrlResponseDto> uploadUrl(
            @Valid @RequestBody UploadUrlRequestDto request
    ) {
        return ResponseEntity.ok(homeSlideService.uploadUrl(request));
    }

    @GetMapping
    @Operation(summary = "Get all home slides")
    public ResponseEntity<List<HomeSlideResponseDto>> getAll() {
        return ResponseEntity.ok(homeSlideService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get home slide by ID")
    public ResponseEntity<HomeSlideResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(homeSlideService.getById(id));
    }

    @PostMapping
    @Operation(summary = "Create home slide")
    public ResponseEntity<HomeSlideResponseDto> create(
            @Valid @RequestBody HomeSlideRequestDto request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(homeSlideService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update home slide")
    public ResponseEntity<HomeSlideResponseDto> update(
            @PathVariable Long id,
            @Valid @RequestBody HomeSlideRequestDto request
    ) {
        return ResponseEntity.ok(homeSlideService.update(id, request));
    }

    @PatchMapping("/{id}/publish")
    @Operation(summary = "Publish or unpublish home slide")
    public ResponseEntity<HomeSlideResponseDto> togglePublish(
            @PathVariable Long id,
            @RequestBody PublishRequestDto request
    ) {
        return ResponseEntity.ok(homeSlideService.updatePublished(id, request.isPublished()));
    }

    @PatchMapping("/reorder")
    @Operation(summary = "Reorder home slides")
    public ResponseEntity<Void> reorder(
            @Valid @RequestBody ReorderHomeSlideRequestDto request
    ) {
        homeSlideService.reorder(request.getIds());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete home slide")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        homeSlideService.delete(id);
        return ResponseEntity.noContent().build();
    }
}










