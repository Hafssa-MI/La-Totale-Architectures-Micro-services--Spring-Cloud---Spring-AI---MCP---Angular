package net.hmi.notificationservice.service;

import net.hmi.notificationservice.entities.Notification;
import net.hmi.notificationservice.events.CreditDecidedEvent;
import net.hmi.notificationservice.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    /** Idempotent : un même eventId ne produit qu'une seule notification. */
    public void handle(CreditDecidedEvent e) {
        if (e == null || e.eventId() == null) return;
        if (repository.existsByEventId(e.eventId())) {
            log.info("Evenement {} deja traite : ignore (pas de doublon)", e.eventId());
            return;
        }
        Notification n = new Notification();
        n.setEventId(e.eventId());
        n.setCustomerSub(e.customerSub());
        n.setReference(e.reference());
        n.setStatus(e.status());
        n.setCreatedAt(Instant.now());
        n.setMessage(buildMessage(e));
        try {
            repository.save(n);
            log.info("Notification creee pour {} ({})", e.reference(), e.status());
        } catch (DataIntegrityViolationException dup) {
            // course entre deux livraisons simultanées : la contrainte unique a tranché
            log.info("Evenement {} deja traite (contrainte unique)", e.eventId());
        }
    }

    private String buildMessage(CreditDecidedEvent e) {
        String verdict = "ACCEPTED".equals(e.status()) ? "acceptée" : "refusée";
        return "Votre demande de crédit " + e.reference() + " (" + e.amount() + " sur "
                + e.durationMonths() + " mois) a été " + verdict + ". Motif : " + e.reason();
    }
}
