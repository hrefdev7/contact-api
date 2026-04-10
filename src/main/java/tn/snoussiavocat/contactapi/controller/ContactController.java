package tn.snoussiavocat.contactapi.controller;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.snoussiavocat.contactapi.dto.ApiResponse;
import tn.snoussiavocat.contactapi.dto.ContactDTO;
import tn.snoussiavocat.contactapi.service.ContactService;

@RestController
@RequestMapping("/api/contact")
public class ContactController {

    private static final Logger log = LoggerFactory.getLogger(ContactController.class);

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse> submitContact(
            @Valid @RequestBody ContactDTO dto,
            HttpServletRequest request) {

        String clientIp = extractClientIp(request);
        log.info("[REQUEST] POST /api/contact depuis IP={}", clientIp);

        contactService.saveContact(dto, clientIp);

        return ResponseEntity.ok(ApiResponse.ok(
                "Votre message a bien été envoyé. Nous vous répondrons rapidement."));
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}