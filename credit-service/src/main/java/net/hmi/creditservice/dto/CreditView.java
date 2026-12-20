package net.hmi.creditservice.dto;

import net.hmi.creditservice.entities.CreditRequest;

import java.math.BigDecimal;
import java.time.Instant;

public record CreditView(String reference, String customerSub, String customerUsername,
                         BigDecimal amount, int durationMonths, String status, String channel,
                         Instant createdAt, Instant decidedAt, String decisionReason, String decidedBy) {
    public static CreditView of(CreditRequest r) {
        return new CreditView(r.getReference(), r.getCustomerSub(), r.getCustomerUsername(),
                r.getAmount(), r.getDurationMonths(), r.getStatus().name(), r.getChannel().name(),
                r.getCreatedAt(), r.getDecidedAt(), r.getDecisionReason(), r.getDecidedBy());
    }
}
