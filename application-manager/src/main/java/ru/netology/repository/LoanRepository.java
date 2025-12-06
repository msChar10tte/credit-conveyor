package ru.netology.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.netology.entity.LoanApplication;

import java.util.UUID;

@Repository
public interface LoanRepository extends JpaRepository<LoanApplication, UUID> {}