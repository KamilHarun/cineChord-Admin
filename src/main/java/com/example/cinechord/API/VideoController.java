package com.example.cinechord.API;

import com.example.cinechord.Service.R2Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/r2/**")
@RequiredArgsConstructor
public class VideoController {

    private final R2Service r2Service;

    @PostMapping("/get-upload-url")
    public ResponseEntity<?> getUploadUrl(@RequestParam String fileName,
                                          @RequestParam String contentType) {
        return ResponseEntity.ok(r2Service.generateUploadUrl(fileName , contentType));
    }
}
