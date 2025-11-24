package com.example.cinechord.API;

import com.example.cinechord.Dto.AboutResponseDto;
import com.example.cinechord.Dto.ContactRequestDto;
import com.example.cinechord.Dto.ServiceResponseDto;
import com.example.cinechord.Dto.WorkResponseDto;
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

import static org.springframework.http.HttpStatus.OK;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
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
    @GetMapping("service")
    public ResponseEntity<Page<ServiceResponseDto>> getALLService(
           @PageableDefault(size = 9 , sort = "sortOrder") Pageable pageable) {
        return new ResponseEntity<>(servicesService.getAllService(pageable) ,OK);
    }
                          //ABOUT
    @GetMapping("/about")
    public ResponseEntity<AboutResponseDto> getAboutInfo(){
        return new ResponseEntity<>(aboutService.getAboutInfos() ,OK);
    }
                            //CONTACT
    @PostMapping("/createMessage")
    public ResponseEntity<String> sendMessage (@RequestBody @Valid ContactRequestDto contactRequestDto){
        try {
            // 1. Gələn məlumatı yoxlayaq
            System.out.println("=======================================");
            System.out.println("📩 YENİ SORĞU GƏLDİ: " + contactRequestDto);
            System.out.println("=======================================");

            // 2. Service-i çağıraq
            contactService.sendMessage(contactRequestDto);

            return ResponseEntity.ok("Mesajınız göndərildi!");

        } catch (Exception e) {
            // 3. XƏTA ÇIXSA BURADA TUTACAQ VƏ ÇAP EDƏCƏK
            System.err.println("❌❌❌ KRİTİK XƏTA BAŞ VERDİ ❌❌❌");
            e.printStackTrace(); // <--- ƏN VACİB HİSSƏ BUDUR
            return ResponseEntity.status(500).body("Server Xətası: " + e.getMessage());
        }
    }




}
