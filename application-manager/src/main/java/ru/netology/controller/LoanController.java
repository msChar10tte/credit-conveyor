package ru.netology.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.netology.dto.LoanRequestDto;
import ru.netology.service.LoanService;

import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class LoanController {
    private final LoanService service;

    @PostMapping
    public UUID create(@RequestBody LoanRequestDto request) {
        return service.register(request);
    }

    @GetMapping("/{id}/status")
    public String getStatus(@PathVariable UUID id) {
        return service.getStatus(id);
    }
}
