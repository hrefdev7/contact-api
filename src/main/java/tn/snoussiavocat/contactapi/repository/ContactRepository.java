package tn.snoussiavocat.contactapi.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.snoussiavocat.contactapi.entity.Contact;

import java.time.LocalDateTime;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {

    long countByClientIpAndCreatedAtAfter(String clientIp, LocalDateTime since);

    Page<Contact> findAllByOrderByCreatedAtDesc(Pageable pageable);
}