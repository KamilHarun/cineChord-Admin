package com.example.cinechord.API;

import com.example.cinechord.Dto.AboutRequestDto;
import com.example.cinechord.Dto.AboutResponseDto;
import com.example.cinechord.Service.AboutService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import static org.springframework.http.HttpStatus.OK;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/about")
@CrossOrigin(origins = "*")
public class AboutController {

    private final AboutService aboutService;

    @GetMapping("/getAbout")
    public ResponseEntity<AboutResponseDto> getAbout() {
        return new ResponseEntity<>(aboutService.getAboutInfos() , OK);
    }

    @PutMapping("/updateAbout")
    public ResponseEntity<AboutResponseDto> updateAbout(
            @ModelAttribute AboutRequestDto request,
            @RequestParam(value = "videoFile", required = false) MultipartFile videoFile    ) {
        return ResponseEntity.ok(aboutService.updateAboutPage(request, videoFile));
    }
}
