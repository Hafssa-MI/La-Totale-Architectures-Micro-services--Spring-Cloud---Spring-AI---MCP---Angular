package net.hmi.notificationservice.entities;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "notification", uniqueConstraints = @UniqueConstraint(columnNames = "eventId"))
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /** Contrainte d'unicité : garantit au plus une notification par événement. */
    @Column(nullable = false)
    private String eventId;
    @Column(nullable = false)
    private String customerSub;
    private String reference;
    private String status;
    @Column(length = 1000)
    private String message;
    private Instant createdAt;
    private boolean read;

    public Long getId() { return id; }
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getCustomerSub() { return customerSub; }
    public void setCustomerSub(String customerSub) { this.customerSub = customerSub; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
}
