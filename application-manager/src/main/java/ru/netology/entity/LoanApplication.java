package ru.netology.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Data
public class LoanApplication {
    @Id
    private UUID id;
    private BigDecimal amount;
    private Integer term;
    private BigDecimal income;
    private BigDecimal currentLoad;
    private Integer rating;

    @Enumerated(EnumType.STRING)
    private LoanStatus status;

    public enum LoanStatus {
        IN_PROGRESS, APPROVED, REJECTED
    }
}