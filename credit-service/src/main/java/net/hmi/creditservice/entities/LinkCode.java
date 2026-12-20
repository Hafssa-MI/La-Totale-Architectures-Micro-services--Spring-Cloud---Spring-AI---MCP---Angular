package net.hmi.creditservice.entities;

import jakarta.persistence.*;
import java.time.Instant;

/** Code à usage unique généré depuis une session Angular authentifiée. */
@Entity
@Table(name = "link_code")
public class LinkCode {
    @Id
    private String code;
    @Column(nullable = false)
    private String customerSub;
    private String customerUsername;
    @Column(nullable = false)
    private Instant expiresAt;
    private boolean used;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getCustomerSub() { return customerSub; }
    public void setCustomerSub(String customerSub) { this.customerSub = customerSub; }
    public String getCustomerUsername() { return customerUsername; }
    public void setCustomerUsername(String customerUsername) { this.customerUsername = customerUsername; }
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
    public boolean isUsed() { return used; }
    public void setUsed(boolean used) { this.used = used; }
}
