package com.lostfound.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "item_logs")
public class ItemLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long logId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private Item item;

    @Column(length = 50)
    private String action;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "performed_by")
    private User performedBy;

    private LocalDateTime timestamp;

    @Column(length = 255)
    private String remarks;

    public ItemLog() {
        // JPA requires a no-args constructor
    }

    public ItemLog(Long logId, Item item, String action, User performedBy, LocalDateTime timestamp, String remarks) {
        this.logId = logId;
        this.item = item;
        this.action = action;
        this.performedBy = performedBy;
        this.timestamp = timestamp;
        this.remarks = remarks;
    }

    public Long getLogId() {
        return logId;
    }

    public void setLogId(Long logId) {
        this.logId = logId;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public User getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(User performedBy) {
        this.performedBy = performedBy;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
