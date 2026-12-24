package com.pantrynoir.impact.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "USER_IMPACT")
public class UserImpact {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_impact_seq_gen")
    @SequenceGenerator(name = "user_impact_seq_gen", sequenceName = "USER_IMPACT_SEQ", allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    @Column(name = "USER_ID", nullable = false, unique = true)
    private Long userId;

    @Column(name = "RESCUED_ITEMS", nullable = false)
    private int rescuedItems;

    @Column(name = "EXPIRED_ITEMS", nullable = false)
    private int expiredItems;

    @Column(name = "COOKING_SESSIONS", nullable = false)
    private int cookingSessions;

    @Column(name = "UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void touch() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public int getRescuedItems() { return rescuedItems; }
    public void setRescuedItems(int rescuedItems) { this.rescuedItems = rescuedItems; }

    public int getExpiredItems() { return expiredItems; }
    public void setExpiredItems(int expiredItems) { this.expiredItems = expiredItems; }

    public int getCookingSessions() { return cookingSessions; }
    public void setCookingSessions(int cookingSessions) { this.cookingSessions = cookingSessions; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
