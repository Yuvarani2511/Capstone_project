package com.example.demo.service;

import com.example.demo.model.AIClassification;
import com.example.demo.dto.AIClassificationDTO;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Ticket;
import com.example.demo.repository.AIClassificationRepository;
import com.example.demo.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AIClassificationService {

    private final AIClassificationRepository aiRepository;
    private final TicketRepository ticketRepository;

    public AIClassificationDTO getClassificationByTicket(Long ticketId) {
        AIClassification classification = aiRepository.findByTicketTicketId(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("AIClassification", "ticketId", ticketId));
        return mapToDTO(classification);
    }

    public AIClassificationDTO saveOrUpdateClassification(AIClassificationDTO dto) {
        Ticket ticket = ticketRepository.findById(dto.getTicketId())
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", dto.getTicketId()));

        AIClassification classification = AIClassification.builder()
                .ticket(ticket)
                .categoryLabel(dto.getCategoryLabel())
                .confidenceScore(dto.getConfidenceScore())
                .agentApproved(dto.getAgentApproved())
                .build();

        AIClassification saved = aiRepository.save(classification);
        return mapToDTO(saved);
    }

    private AIClassificationDTO mapToDTO(AIClassification classification) {
        return AIClassificationDTO.builder()
                .aiClassificationId(classification.getAiClassificationId())
                .ticketId(classification.getTicket().getTicketId())
                .categoryLabel(classification.getCategoryLabel())
                .confidenceScore(classification.getConfidenceScore())
                .agentApproved(classification.getAgentApproved())
                .build();
    }
}
