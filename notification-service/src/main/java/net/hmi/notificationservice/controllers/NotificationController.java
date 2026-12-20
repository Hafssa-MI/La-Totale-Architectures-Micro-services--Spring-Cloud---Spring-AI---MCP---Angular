package net.hmi.notificationservice.controllers;

import net.hmi.notificationservice.entities.Notification;
import net.hmi.notificationservice.repository.NotificationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationController {
    private final NotificationRepository repository;

    public NotificationController(NotificationRepository repository) {
        this.repository = repository;
    }

    /** Un client ne voit que ses propres notifications (filtre sur le "sub" du jeton). */
    @GetMapping("/mine")
    public List<Notification> mine(Authentication auth) {
        return repository.findByCustomerSubOrderByCreatedAtDesc(((Jwt) auth.getPrincipal()).getSubject());
    }

    @PutMapping("/{id}/read")
    public Notification markRead(@PathVariable Long id, Authentication auth) {
        Notification n = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!n.getCustomerSub().equals(((Jwt) auth.getPrincipal()).getSubject())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        n.setRead(true);
        return repository.save(n);
    }
}
