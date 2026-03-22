package com.home.recipe.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "guest_codes")
public class GuestCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 6)
    private String code;

    @Column(length = 200)
    private String description;

    @Column(nullable = false)
    private Integer maxUses = -1;  // -1 means unlimited

    @Column(nullable = false)
    private Integer usedCount = 0;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private GuestCodeStatus status = GuestCodeStatus.ACTIVE;

    private LocalDateTime expiresAt;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum GuestCodeStatus {
        ACTIVE,     // Can be used
        DISABLED,   // Manually disabled
        EXPIRED     // Expired by time or usage
    }

    public boolean isValid() {
        if (status != GuestCodeStatus.ACTIVE) {
            return false;
        }
        if (expiresAt != null && LocalDateTime.now().isAfter(expiresAt)) {
            return false;
        }
        if (maxUses > 0 && usedCount >= maxUses) {
            return false;
        }
        return true;
    }

    public void incrementUsage() {
        this.usedCount++;
        if (maxUses > 0 && this.usedCount >= maxUses) {
            this.status = GuestCodeStatus.EXPIRED;
        }
    }
}
