package com.example.demo.service;

import com.example.demo.dto.SLARequestDTO;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.SLA;
import com.example.demo.model.enums.Priority;
import com.example.demo.model.enums.Severity;
import com.example.demo.repository.SLARepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SLAService {

    private final SLARepository slaRepository;

    public SLARequestDTO createOrUpdate(SLARequestDTO dto) {
        SLA sla;
        if (dto.getSlaId() != null) {
            sla = slaRepository.findById(dto.getSlaId())
                    .orElseThrow(() -> new ResourceNotFoundException("SLA", "id", dto.getSlaId()));
            sla.setSeverity(Severity.valueOf(dto.getSeverity().toUpperCase()));
            sla.setPriority(Priority.valueOf(dto.getPriority().toUpperCase()));
            sla.setTimeLimitHr(dto.getTimeLimitHr());
        } else {
            sla = SLA.builder()
                    .severity(Severity.valueOf(dto.getSeverity().toUpperCase()))
                    .priority(Priority.valueOf(dto.getPriority().toUpperCase()))
                    .timeLimitHr(dto.getTimeLimitHr())
                    .build();
        }
        SLA saved = slaRepository.save(sla);
        return mapToDTO(saved);
    }

    public List<SLARequestDTO> getAll() {
        return slaRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private SLARequestDTO mapToDTO(SLA sla) {
        return SLARequestDTO.builder()
                .slaId(sla.getSlaId())
                .severity(sla.getSeverity().name())
                .priority(sla.getPriority().name())
                .timeLimitHr(sla.getTimeLimitHr())
                .build();
    }
}
