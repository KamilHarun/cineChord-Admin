package com.example.cinechord.API;

import com.example.cinechord.Dto.request.ContactRequestDto;
import com.example.cinechord.Dto.response.*;
import com.example.cinechord.Enum.WorkGroup;
import com.example.cinechord.Service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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

    // Bir səhifədə icazə verilən maksimum iş sayı (sui-istifadədən qorunmaq üçün)
    private static final int MAX_PAGE_SIZE = 24;

    private final WorkService workService;
    private final ServicesService servicesService;
    private final AboutService aboutService;
    private final ContactService contactService;
    private final BackstageItemService backstageItemService;

    // ===================== WORKS & PORTFOLIO =====================

    /**
     * Works səhifəsi.
     * category: all | films | commercial | clips (boş/yanlış dəyər = all)
     * Filtr və səhifələmə serverdə aparılır, sıralama (sortOrder, id) servisdə sabitdir.
     */
    @GetMapping("/works")
    public ResponseEntity<Page<WorkResponseDto>> getGalleryWorks(
            @RequestParam(name = "category", required = false) String category,
            @PageableDefault(size = 6) Pageable pageable) {

        WorkGroup group = WorkGroup.from(category);

        Pageable safe = PageRequest.of(
                Math.max(pageable.getPageNumber(), 0),
                Math.min(Math.max(pageable.getPageSize(), 1), MAX_PAGE_SIZE));

        return new ResponseEntity<>(workService.getGalleryWorks(group, safe), OK);
    }

    @GetMapping("/archive")
    public ResponseEntity<List<WorkResponseDto>> getArchiveWorks() {
        return new ResponseEntity<>(workService.getArchiveWorks(), OK);
    }

    @GetMapping("/feature")
    public ResponseEntity<Page<WorkResponseDto>> getFeatureWorks(
            @PageableDefault(size = 9, sort = "sortOrder") Pageable pageable) {
        return new ResponseEntity<>(workService.getFeatureWorks(pageable), OK);
    }

    // ===================== SERVICE =====================

    @GetMapping("/service")
    public ResponseEntity<List<ServiceResponseDto>> getAllService(
            @RequestParam(value = "lang", required = false, defaultValue = "en") String lang) {
        return new ResponseEntity<>(servicesService.getAllService(lang), OK);
    }

    // ===================== ABOUT =====================

    @GetMapping("/about")
    public ResponseEntity<AboutResponseDto> getAboutInfo(
            @RequestParam(value = "lang", required = false) String lang) {
        return new ResponseEntity<>(aboutService.getAboutInfos(lang), OK);
    }

    // ===================== CONTACT =====================

    @PostMapping("/createMessage")
    public ResponseEntity<String> sendMessage(
            @RequestBody @Valid ContactRequestDto contactRequestDto) {
        contactService.sendMessage(contactRequestDto);
        return ResponseEntity.ok("Mesajınız göndərildi!");
    }

    @GetMapping("/contact")
    public ResponseEntity<List<ContactResponseDto>> getContacts() {
        return new ResponseEntity<>(contactService.getContactInfos(), OK);
    }

    // ===================== BACKSTAGE =====================

    @GetMapping("/backstage")
    public ResponseEntity<List<PublicBackstageItemDto>> getPublishedBackstage() {
        return new ResponseEntity<>(backstageItemService.getPublished(), OK);
    }
}