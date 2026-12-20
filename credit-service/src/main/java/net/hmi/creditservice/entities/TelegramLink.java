package net.hmi.creditservice.entities;

import jakarta.persistence.*;
import java.time.Instant;

/** Association Telegram chat -> identité E-Bank vérifiée. */
@Entity
@Table(name = "telegram_link")
public class TelegramLink {
    @Id
    private Long chatId;
    @Column(nullable = false)
    private String customerSub;
    private String customerUsername;
    private Instant linkedAt;

    public Long getChatId() { return chatId; }
    public void setChatId(Long chatId) { this.chatId = chatId; }
    public String getCustomerSub() { return customerSub; }
    public void setCustomerSub(String customerSub) { this.customerSub = customerSub; }
    public String getCustomerUsername() { return customerUsername; }
    public void setCustomerUsername(String customerUsername) { this.customerUsername = customerUsername; }
    public Instant getLinkedAt() { return linkedAt; }
    public void setLinkedAt(Instant linkedAt) { this.linkedAt = linkedAt; }
}
