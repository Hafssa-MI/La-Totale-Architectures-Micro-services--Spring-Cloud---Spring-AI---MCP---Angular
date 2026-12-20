package net.hmi.creditservice.events;

import java.math.BigDecimal;

/**
 * Événement publié sur Kafka (clé = référence de la demande).
 * eventId est unique et stable : un rejeu republie le MÊME identifiant.
 */
public record CreditEvent(String eventId, String eventType, String reference,
                          String customerSub, String customerUsername,
                          BigDecimal amount, int durationMonths,
                          String status, String reason, String channel, String occurredAt) {
    public static final String CREATED = "CREDIT_CREATED";
    public static final String DECIDED = "CREDIT_DECIDED";
}
