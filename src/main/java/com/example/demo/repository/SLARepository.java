package com.example.demo.repository;

import com.example.demo.model.SLA;
import com.example.demo.model.enums.Priority;
import com.example.demo.model.enums.Severity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SLARepository extends JpaRepository<SLA, Long> {
    Optional<SLA> findBySeverityAndPriority(Severity severity, Priority priority);
}
