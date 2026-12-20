package net.hmi.creditservice.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "credit_request")
public class CreditRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String reference;
    /** Identité vérifiée (claim "sub" Keycloak) du client propriétaire. */
    @Column(nullable = false)
    private String customerSub;
    private String customerUsername;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false)
    private int durationMonths;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private CreditStatus status = CreditStatus.PENDING;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Channel channel;
    @Column(nullable = false)
    private Instant createdAt;
    private Instant decidedAt;
    private String decisionReason;
    private String decidedBy;
    /** Identifiants uniques des événements Kafka (stables : permettent le rejeu sans doublon). */
    @Column(nullable = false)
    private String createdEventId;
    private String decidedEventId;

    public Long getId() { return id; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getCustomerSub() { return customerSub; }
    public void setCustomerSub(String customerSub) { this.customerSub = customerSub; }
    public String getCustomerUsername() { return customerUsername; }
    public void setCustomerUsername(String customerUsername) { this.customerUsername = customerUsername; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public int getDurationMonths() { return durationMonths; }
    public void setDurationMonths(int durationMonths) { this.durationMonths = durationMonths; }
    public CreditStatus getStatus() { return status; }
    public void setStatus(CreditStatus status) { this.status = status; }
    public Channel getChannel() { return channel; }
    public void setChannel(Channel channel) { this.channel = channel; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getDecidedAt() { return decidedAt; }
    public void setDecidedAt(Instant decidedAt) { this.decidedAt = decidedAt; }
    public String getDecisionReason() { return decisionReason; }
    public void setDecisionReason(String decisionReason) { this.decisionReason = decisionReason; }
    public String getDecidedBy() { return decidedBy; }
    public void setDecidedBy(String decidedBy) { this.decidedBy = decidedBy; }
    public String getCreatedEventId() { return createdEventId; }
    public void setCreatedEventId(String createdEventId) { this.createdEventId = createdEventId; }
    public String getDecidedEventId() { return decidedEventId; }
    public void setDecidedEventId(String decidedEventId) { this.decidedEventId = decidedEventId; }
}
