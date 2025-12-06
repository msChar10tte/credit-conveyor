package ru.netology.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.netology.dto.LoanRequestDto;
import ru.netology.entity.LoanApplication;
import ru.netology.event.LoanApplicationEvent;
import ru.netology.repository.LoanRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanService {
    private final LoanRepository repository;
    private final KafkaTemplate<String, LoanApplicationEvent> kafkaTemplate;

    @Value("${app.kafka.topic}")
    private String topic;

    @Transactional
    public UUID register(LoanRequestDto dto) {
        UUID id = UUID.randomUUID();

        LoanApplication entity = new LoanApplication();
        entity.setId(id);
        entity.setAmount(dto.getAmount());
        entity.setTerm(dto.getTerm());
        entity.setIncome(dto.getIncome());
        entity.setCurrentLoad(dto.getCurrentLoad());
        entity.setRating(dto.getRating());
        entity.setStatus(LoanApplication.LoanStatus.IN_PROGRESS);

        repository.save(entity);

        LoanApplicationEvent event = new LoanApplicationEvent(
                id, dto.getAmount(), dto.getTerm(), dto.getIncome(), dto.getCurrentLoad()
        );

        kafkaTemplate.send(topic, id.toString(), event);
        log.info("Заявка {} сохранена и отправлена в Kafka", id);
        return id;
    }

    public String getStatus(UUID id) {
        return repository.findById(id)
                .map(app -> app.getStatus().name())
                .orElse("NOT_FOUND");
    }

    @Transactional
    public void updateStatus(UUID id, String statusStr) {
        repository.findById(id).ifPresent(app -> {
            app.setStatus(LoanApplication.LoanStatus.valueOf(statusStr));
            repository.save(app);
            log.info("Статус заявки {} обновлен на {}", id, statusStr);
        });
    }
}