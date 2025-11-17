package com.example.demo.repository;

import com.example.demo.model.TicketActionLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketActionLogRepository extends JpaRepository<TicketActionLog, Long> {
    List<TicketActionLog> findByTicketTicketId(Long ticketId);
}
