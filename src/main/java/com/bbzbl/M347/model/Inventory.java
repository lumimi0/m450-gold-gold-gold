package com.bbzbl.M347.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory")
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @Column(name = "obtained_at", nullable = false)
    private LocalDateTime obtainedAt;

    public Inventory() {
        this.obtainedAt = LocalDateTime.now();
    }

    public Inventory(Long id, Long userId, Item item, LocalDateTime obtainedAt) {
        this.id = id;
        this.userId = userId;
        this.item = item;
        this.obtainedAt = obtainedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public LocalDateTime getObtainedAt() {
        return obtainedAt;
    }

    public void setObtainedAt(LocalDateTime obtainedAt) {
        this.obtainedAt = obtainedAt;
    }

    @Override
    public String toString() {
        return "Inventory{" +
                "id=" + id +
                ", userId=" + userId +
                ", item=" + item +
                ", obtainedAt=" + obtainedAt +
                '}';
    }
}