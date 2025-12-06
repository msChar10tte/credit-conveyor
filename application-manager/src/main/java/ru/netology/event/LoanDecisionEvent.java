package ru.netology.event;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
public class LoanDecisionEvent {
    private UUID applicationId;
    private String status;
}