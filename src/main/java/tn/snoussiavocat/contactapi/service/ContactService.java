package tn.snoussiavocat.contactapi.service;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tn.snoussiavocat.contactapi.dto.ContactDTO;
import tn.snoussiavocat.contactapi.entity.Contact;
import tn.snoussiavocat.contactapi.exception.SpamException;
import tn.snoussiavocat.contactapi.repository.ContactRepository;

import java.time.LocalDateTime;

@Service
public class ContactService {

    private static final Logger log = LoggerFactory.getLogger(ContactService.class);
    private static final int MAX_MESSAGES_PER_WINDOW = 3;
    private static final int WINDOW_MINUTES = 10;

    private final ContactRepository contactRepository;

    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    public void saveContact(ContactDTO dto, String clientIp) {

        // Vérification honeypot
        if (dto.getWebsite() != null && !dto.getWebsite().isBlank()) {
            log.warn("[SPAM-HONEYPOT] Rejeté depuis IP={}", clientIp);
            return;
        }

        // Vérification rate limit
        LocalDateTime since = LocalDateTime.now().minusMinutes(WINDOW_MINUTES);
        long recentCount = contactRepository.countByClientIpAndCreatedAtAfter(clientIp, since);

        if (recentCount >= MAX_MESSAGES_PER_WINDOW) {
            log.warn("[SPAM-RATELIMIT] IP={} a dépassé la limite", clientIp);
            throw new SpamException("Trop de messages envoyés. Veuillez réessayer dans quelques minutes.");
        }

        // Sauvegarde
        Contact contact = new Contact();
        contact.setName(dto.getName().trim());
        contact.setEmail(dto.getEmail().trim().toLowerCase());
        contact.setMessage(dto.getMessage().trim());
        contact.setClientIp(clientIp);

        contactRepository.save(contact);

        log.info("[CONTACT] Nouveau message de {} ({}) IP={}",
                contact.getName(), contact.getEmail(), clientIp);
    }
}