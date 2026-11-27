package com.example.cinechord.API.adminAPI;


import com.example.cinechord.Service.R2Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/r2")
@RequiredArgsConstructor
public class R2Controller {
        private final R2Service r2Service;

        @PostMapping("/get-upload-url")
        public ResponseEntity<Map<String, String>> getUploadUrl(
                @RequestParam String fileName,
                @RequestParam String contentType
        ) {

            Map<String, String> result =
                    r2Service.generateUploadUrl(fileName, contentType);

            return ResponseEntity.ok(result);
        }

        @DeleteMapping("/video")
        public ResponseEntity<Void> deleteVideo(
                @RequestParam String fileKey
        ) {

            r2Service.deleteVideo(fileKey);

            return ResponseEntity.noContent().build();
        }
    }