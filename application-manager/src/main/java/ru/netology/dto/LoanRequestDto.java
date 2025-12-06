package ru.netology.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class LoanRequestDto {
    private BigDecimal amount;
    private Integer term;
    private BigDecimal income;
    private BigDecimal currentLoad;
    private Integer rating;
}