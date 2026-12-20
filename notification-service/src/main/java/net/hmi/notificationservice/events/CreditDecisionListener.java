package net.hmi.notificationservice.events;

import net.hmi.notificationservice.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CreditDecisionListener {
    private final NotificationService service;

    public CreditDecisionListener(NotificationService service) {
        this.service = service;
    }

    @KafkaListener(topics = "credit.decided", groupId = "notification-service")
    public void onDecision(CreditDecidedEvent event) {
        service.handle(event);
    }
}
