package com.example.cinechord.API.adminAPI;

import com.example.cinechord.Dto.request.AboutRequestDto;
import com.example.cinechord.Dto.request.TeamMemberRequestDto;
import com.example.cinechord.Dto.response.AboutResponseDto;
import com.example.cinechord.Dto.response.TeamMemberResponseDto;
import com.example.cinechord.Service.AboutService;
import com.example.cinechord.Service.ServicesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static org.springframework.http.HttpStatus.OK;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/about")
public class AdminAboutController {

    private final AboutService aboutService;
    private final ServicesService servicesService;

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

    // ============== WHY CINECHORD MEDIA ==============

    @PostMapping("/why-media")
    public ResponseEntity<AboutResponseDto> updateWhyMedia(
            @RequestParam("whyMediaFile")  MultipartFile whyMediaFile,
            @RequestParam("whyMediaType") String whyMediaType
    ){
        return ResponseEntity.ok(aboutService.updateWhyMedia(whyMediaFile, whyMediaType));
    }

    @DeleteMapping("/why-media")
    public ResponseEntity<Void> deleteWhyMedia() {
        aboutService.deleteWhyMedia();
        return ResponseEntity.noContent().build();
    }

    // ============== TEAM MEMBERS  ==============

    @GetMapping("/team")
    public ResponseEntity <List<TeamMemberResponseDto>>getTeam(@RequestParam(value = "lang" , required = false ,
            defaultValue = "en") String lang) {
        return ResponseEntity.ok(aboutService.getAllTeamMembers(lang));
    }

    @PostMapping("/team")
    public ResponseEntity<TeamMemberResponseDto> addTeamMember(@ModelAttribute TeamMemberRequestDto teamMemberRequestDto,
                                                          @RequestParam("imageFile") MultipartFile imageFile) {
        return new ResponseEntity<>(aboutService.addTeamMember(teamMemberRequestDto , imageFile) , OK);
    }

    @PutMapping("/team/{id}")
    public ResponseEntity<TeamMemberResponseDto> updateTeamMember(@ModelAttribute TeamMemberRequestDto teamMemberRequestDto,
                                                             @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                                                             @PathVariable Long id){
        return new ResponseEntity<>(aboutService.updateMembers(teamMemberRequestDto , imageFile , id) ,OK);
    }

    @DeleteMapping("/team/{id}")
    public ResponseEntity<Void> deleteTeamMember(@PathVariable Long id){
        aboutService.deleteTeamMember(id);
        return ResponseEntity.noContent().build();
    }

}
