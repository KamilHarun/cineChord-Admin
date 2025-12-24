package com.example.cinechord.API.adminAPI;

import com.example.cinechord.Dto.request.AboutRequestDto;
import com.example.cinechord.Dto.response.AboutResponseDto;
import com.example.cinechord.Service.AboutService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import static org.springframework.http.HttpStatus.OK;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/about")
@CrossOrigin(origins = "*")
public class AdminAboutController {

    private final AboutService aboutService;

    @GetMapping("/getAbout")
    public ResponseEntity<AboutResponseDto> getAbout(
            @RequestParam(value = "lang", required = false, defaultValue = "en") String lang)
    {
        return new ResponseEntity<>(aboutService.getAboutInfos(lang) , OK);
    }

    @PutMapping("/updateAbout")
    public ResponseEntity<AboutResponseDto> updateAbout(
            @ModelAttribute AboutRequestDto request,
            @RequestParam(value = "videoFile", required = false) MultipartFile videoFile    ) {
        return ResponseEntity.ok(aboutService.updateAboutPage(request, videoFile));
    }
}
