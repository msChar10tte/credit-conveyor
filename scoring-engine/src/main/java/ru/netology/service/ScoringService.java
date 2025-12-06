package ru.netology.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import ru.netology.event.LoanApplicationEvent;
import ru.netology.event.LoanDecisionEvent;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScoringService {
    private final RabbitTemplate rabbitTemplate;

    @Value("${app.rabbitmq.exchange}")
    private String exchange;

    @Value("${app.rabbitmq.routing-key}")
    private String routingKey;

    @KafkaListener(topics = "${app.kafka.topic}", groupId = "scoring-group")
    public void processApplication(LoanApplicationEvent event) {
        log.info("Скоринг получил заявку: {}", event.getApplicationId());

        boolean isApproved = calculateScore(event);

        LoanDecisionEvent decision = new LoanDecisionEvent();
        decision.setApplicationId(event.getApplicationId());
        decision.setStatus(isApproved ? "APPROVED" : "REJECTED");

        rabbitTemplate.convertAndSend(exchange, routingKey, decision);
        log.info("Решение отправлено в RabbitMQ: {}", decision.getStatus());
    }

    private boolean calculateScore(LoanApplicationEvent event) {
        if (event.getTerm() == 0) return false;

        BigDecimal monthlyPayment = event.getAmount()
                .divide(BigDecimal.valueOf(event.getTerm()), 2, RoundingMode.HALF_UP);

        BigDecimal totalLoad = event.getCurrentLoad().add(monthlyPayment);
        BigDecimal limit = event.getIncome().multiply(BigDecimal.valueOf(0.5));

        return totalLoad.compareTo(limit) <= 0;
    }
}