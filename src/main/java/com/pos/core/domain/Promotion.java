package com.pos.core.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Promotion {
    private int id;
    private String code;
    private BigDecimal discountPercentage;
    private LocalDate validUntil;
    private boolean active;
    private LocalDateTime createdAt;

    public Promotion(int id, String code, BigDecimal discountPercentage, LocalDate validUntil, boolean active,
            LocalDateTime createdAt) {
        this.id = id;
        this.code = code;
        this.discountPercentage = discountPercentage;
        this.validUntil = validUntil;
        this.active = active;
        this.createdAt = createdAt;
    }

    public Promotion(String code, BigDecimal discountPercentage, LocalDate validUntil, boolean active) {
        this.code = code;
        this.discountPercentage = discountPercentage;
        this.validUntil = validUntil;
        this.active = active;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public BigDecimal getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(BigDecimal discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    public void setValidUntil(LocalDate validUntil) {
        this.validUntil = validUntil;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
