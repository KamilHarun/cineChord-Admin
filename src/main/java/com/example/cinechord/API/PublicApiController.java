package com.example.cinechord.API;

import com.example.cinechord.Dto.response.AboutResponseDto;
import com.example.cinechord.Dto.request.ContactRequestDto;
import com.example.cinechord.Dto.response.ContactResponseDto;
import com.example.cinechord.Dto.response.ServiceResponseDto;
import com.example.cinechord.Dto.response.WorkResponseDto;
import com.example.cinechord.Service.AboutService;
import com.example.cinechord.Service.ContactService;
import com.example.cinechord.Service.ServicesService;
import com.example.cinechord.Service.WorkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.HttpStatus.OK;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
public class PublicApiController {

    private final WorkService workService;
    private final ServicesService servicesService;
    private final AboutService aboutService;
    private final ContactService contactService;

                       //Works&Portfolio

    @GetMapping("/works")
    public ResponseEntity<Page<WorkResponseDto>> getAllActiveWorks(
           @PageableDefault(size =9 , sort = "sortOrder") Pageable pageable) {
        return new ResponseEntity<>(workService.getAllActiveWorks(pageable) , OK);
    }

    @GetMapping("/archive")
    public ResponseEntity<Page<WorkResponseDto>> getArchiveWorks(
          @PageableDefault(size = 9 , sort = "sortOrder")  Pageable pageable) {
        return new ResponseEntity<>(workService.getArchiveWorks(pageable) , OK);
    }

    @GetMapping("/feature")
    public ResponseEntity<Page<WorkResponseDto>> getFeatureWorks(
           @PageableDefault(size = 9 , sort = "sortOrder") Pageable pageable) {
        return new ResponseEntity<>(workService.getFeatureWorks(pageable) ,OK);
    }
                          //SERVICE
    @GetMapping("/service")
    public ResponseEntity<List<ServiceResponseDto>> getALLService(
            @RequestParam(value = "lang", required = false, defaultValue = "en") String lang) {
    {
        return new ResponseEntity<>(servicesService.getAllService(lang) ,OK);
    }
    }                 //ABOUT
    @GetMapping("/about")
    public ResponseEntity<AboutResponseDto> getAboutInfo(
            @RequestParam(value = "lang" , required = false) String lang
    ){
        return new ResponseEntity<>(aboutService.getAboutInfos(lang) ,OK);
    }
                            //CONTACT
    @PostMapping("/createMessage")
    public ResponseEntity<String> sendMessage (@RequestBody @Valid ContactRequestDto contactRequestDto){
            contactService.sendMessage(contactRequestDto);
            return ResponseEntity.ok("Mesajınız göndərildi!");
        }

        @GetMapping("/contact")
    public ResponseEntity<List<ContactResponseDto>> getContacts(){
        return new ResponseEntity<>(contactService.getContactInfos(), OK);
        }
    }
