package com.example.cinechord.API;


import com.example.cinechord.Dto.response.PublicHomeSlideDto;
import com.example.cinechord.Service.HomeSlideService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/home-slides")
@RequiredArgsConstructor
public class PublicHomeSlideController {

    private final HomeSlideService homeSlideService;

    @GetMapping
    @Operation(summary = "Get published home slides")
    public ResponseEntity<List<PublicHomeSlideDto>> getPublished() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noCache())
                .body(homeSlideService.getPublished());
    }
}
