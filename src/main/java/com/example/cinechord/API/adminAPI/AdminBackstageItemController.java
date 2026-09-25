package com.example.cinechord.API.adminAPI;

import com.example.cinechord.Dto.response.BackstageItemResponseDto;
import com.example.cinechord.Dto.request.BackstageItemRequestDto;
import com.example.cinechord.Dto.request.PublishRequestDto;
import com.example.cinechord.Dto.request.ReorderBackstageItemsRequestDto;
import com.example.cinechord.Dto.request.UploadUrlRequestDto;
import com.example.cinechord.Dto.response.UploadUrlResponseDto;
import com.example.cinechord.Service.BackstageItemService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin/backstage-item")
@RequiredArgsConstructor
@Slf4j
public class AdminBackstageItemController {
    private final BackstageItemService backstageItemService;

    @PostMapping("/upload-url")
    @Operation(summary = "Generate R2 presigned upload URL")
    public ResponseEntity<UploadUrlResponseDto> generateUploadUrl(
            @Valid @RequestBody UploadUrlRequestDto request
    ) {
        return ResponseEntity.ok(backstageItemService.generateUploadUrl(request)
        );
    }

    @GetMapping
    @Operation(summary = "Get all backstage items")
    public ResponseEntity<List<BackstageItemResponseDto>> getAll() {
        return ResponseEntity.ok(backstageItemService.getAll()
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get backstage item by ID")
    public ResponseEntity<BackstageItemResponseDto> getById(
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(backstageItemService.findById(id)
        );
    }

    @PostMapping
    @Operation(summary = "Create backstage item")
    public ResponseEntity<BackstageItemResponseDto> create(
            @Valid @RequestBody BackstageItemRequestDto request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(backstageItemService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update backstage item")
    public ResponseEntity<BackstageItemResponseDto> update(
            @PathVariable UUID id,
            @Valid @RequestBody BackstageItemRequestDto request
    ) {
        return ResponseEntity.ok(backstageItemService.update(id, request)
        );
    }

    @PatchMapping("/{id}/publish")
    @Operation(summary = "Publish or unpublish backstage item")
    public ResponseEntity<BackstageItemResponseDto> togglePublish(
            @PathVariable UUID id,
            @RequestBody PublishRequestDto request
    ) {
        return ResponseEntity.ok(backstageItemService.updatePublished(
                        id,
                        request.isPublished()
                )
        );
    }

    @PatchMapping("/reorder")
    @Operation(summary = "Reorder backstage items")
    public ResponseEntity<Void> reorder(
            @Valid @RequestBody ReorderBackstageItemsRequestDto request
    ) {
        backstageItemService.reorder(request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete backstage item")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id
    ) {
        backstageItemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}