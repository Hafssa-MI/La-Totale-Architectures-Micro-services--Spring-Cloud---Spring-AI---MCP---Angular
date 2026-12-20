package net.hmi.notificationservice.events;

import java.math.BigDecimal;

/** Vue du consommateur sur l'événement de décision (champs inconnus ignorés). */
public record CreditDecidedEvent(String eventId, String eventType, String reference,
                                 String customerSub, String customerUsername,
                                 BigDecimal amount, int durationMonths,
                                 String status, String reason, String channel, String occurredAt) { }
