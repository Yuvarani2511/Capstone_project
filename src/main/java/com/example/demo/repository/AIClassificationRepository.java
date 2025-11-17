package com.example.demo.repository;

import com.example.demo.model.AIClassification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AIClassificationRepository extends JpaRepository<AIClassification, Long> {
    Optional<AIClassification> findByTicketTicketId(Long ticketId);
}
