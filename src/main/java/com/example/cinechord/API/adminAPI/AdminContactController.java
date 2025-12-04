package com.example.cinechord.API.adminAPI;

import com.example.cinechord.Dto.response.ContactResponseDto;
import com.example.cinechord.Service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/contacts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminContactController {

    private final ContactService contactService;

    // Bütün mesajları gətir
    @GetMapping("/allMessages")
    public ResponseEntity<List<ContactResponseDto>> getAllMessages() {
        return ResponseEntity.ok(contactService.getAllMessages());
    }

    // Oxunmamış mesajları gətir
    @GetMapping("/unread")
    public ResponseEntity<List<ContactResponseDto>> getUnreadMessages() {
        return ResponseEntity.ok(contactService.getUnreadMessages());
    }

    // Mesajı "Oxundu" kimi işarələ
    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id) {
        contactService.markAsRead(id);
        return ResponseEntity.ok().build();
    }

    // Mesajı sil
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMessage(@PathVariable Long id) {
        contactService.deleteMessage(id);
        return ResponseEntity.noContent().build();
    }
}
