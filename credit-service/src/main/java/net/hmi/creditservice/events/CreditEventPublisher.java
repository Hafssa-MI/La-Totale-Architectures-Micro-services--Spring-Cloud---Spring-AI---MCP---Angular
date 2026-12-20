package net.hmi.creditservice.events;

import net.hmi.creditservice.config.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Publie sur Kafka UNIQUEMENT après le commit de la transaction en base
 * (phase AFTER_COMMIT). La référence de la demande sert de clé Kafka.
 */
@Component
public class CreditEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(CreditEventPublisher.class);
    private final KafkaTemplate<String, Object> kafka;

    public CreditEventPublisher(KafkaTemplate<String, Object> kafka) {
        this.kafka = kafka;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onEvent(CreditEvent event) {
        publish(event);
    }

    /** Utilisé aussi par le rejeu manuel (hors transaction). */
    public void publish(CreditEvent event) {
        String topic = CreditEvent.CREATED.equals(event.eventType()) ? KafkaTopics.CREATED : KafkaTopics.DECIDED;
        kafka.send(topic, event.reference(), event).whenComplete((res, ex) -> {
            if (ex != null) log.error("Echec publication {} {} : {}", event.eventType(), event.reference(), ex.getMessage());
            else log.info("Publie {} {} (eventId={}) sur {}", event.eventType(), event.reference(), event.eventId(), topic);
        });
    }
}
