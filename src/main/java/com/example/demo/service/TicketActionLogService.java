package com.example.demo.service;

import com.example.demo.dto.TicketActionLogDTO;
import com.example.demo.model.TicketActionLog;
import com.example.demo.repository.TicketActionLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketActionLogService {

    private final TicketActionLogRepository logRepository;

    public List<TicketActionLogDTO> getLogsForTicket(Long ticketId) {
        return logRepository.findByTicketTicketId(ticketId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private TicketActionLogDTO mapToDTO(TicketActionLog log) {
        return TicketActionLogDTO.builder()
                .actionId(log.getActionId())
                .ticketId(log.getTicket().getTicketId())
                .updatedById(log.getUpdatedBy().getUserId())
                .status(log.getStatus().name())
                .actionNote(log.getActionNote())
                .attachmentUrl(log.getAttachmentUrl())
                .actionTime(log.getActionTime())
                .build();
    }
}
