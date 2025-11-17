package com.example.demo.service;

import com.example.demo.dto.CreateTicketRequestDTO;
import com.example.demo.dto.TicketDTO;
import com.example.demo.dto.UpdateTicketStatusRequestDTO;
import com.example.demo.exception.ApiException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.*;
import com.example.demo.model.enums.Priority;
import com.example.demo.model.enums.Severity;
import com.example.demo.model.enums.Status;
import com.example.demo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketActionLogRepository ticketActionLogRepository;
    private final UserRepository userRepository;
    private final IssueCategoryRepository issueCategoryRepository;
    private final SLARepository slaRepository;
    private final EmailService emailService;

    @Transactional
    public TicketDTO createTicket(CreateTicketRequestDTO dto, Long userId) {
        User createdBy = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        IssueCategory category = issueCategoryRepository.findById(dto.getIssueCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("IssueCategory", "id", dto.getIssueCategoryId()));

        // Convert enums
        Severity severity = Severity.valueOf(dto.getSeverity().toUpperCase());
        Priority priority = Priority.valueOf(dto.getPriority().toUpperCase());

        // Auto pick SLA by severity + priority
        SLA sla = slaRepository.findBySeverityAndPriority(severity, priority)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "SLA", "severity/priority", dto.getSeverity() + "/" + dto.getPriority()));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime slaDeadline = now.plusHours(sla.getTimeLimitHr());

        Ticket ticket = Ticket.builder()
                .createdBy(createdBy)
                .issueDescription(dto.getIssueDescription())
                .status(Status.NEW)
                .severity(severity)
                .priority(priority)
                .issueCategory(category)
                .sla(sla)
                .assignedTo(null)
                .createdAt(now)
                .updatedAt(now)
                .slaDeadline(slaDeadline)
                .location(dto.getLocation()) // ✅ NEW
                .build();

        Ticket saved = ticketRepository.save(ticket);

        emailService.sendTicketCreationEmail(saved);

        return mapToDTO(saved);
    }

    public TicketDTO getTicketById(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", id));
        return mapToDTO(ticket);
    }

    public List<TicketDTO> getTicketsByEngineer(Long engineerId) {
        List<Ticket> tickets = ticketRepository.findByAssignedToUserId(engineerId);
        return tickets.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public List<TicketDTO> getTicketsByCustomer(Long customerId) {
        List<Ticket> tickets = ticketRepository.findByCreatedByUserId(customerId);
        return tickets.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public List<TicketDTO> getAllTickets() {
        return ticketRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Transactional
    public TicketDTO reopenTicket(Long ticketId, Long customerId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId));

        if (!ticket.getCreatedBy().getUserId().equals(customerId)) {
            throw new ApiException("You can only reopen your own tickets", 403);
        }

        ticket.setStatus(Status.REOPENED);
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketRepository.save(ticket);

        TicketActionLog actionLog = TicketActionLog.builder()
                .ticket(ticket)
                .updatedBy(userRepository.findById(customerId)
                        .orElseThrow(() -> new ResourceNotFoundException("User", "id", customerId)))
                .status(Status.REOPENED)
                .actionNote("Ticket reopened by customer")
                .actionTime(LocalDateTime.now())
                .build();
        ticketActionLogRepository.save(actionLog);

        return mapToDTO(ticket);
    }

    @Transactional
    public TicketDTO updateStatus(Long ticketId, UpdateTicketStatusRequestDTO request, Long updatedById) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId));
        User updatedBy = userRepository.findById(updatedById)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", updatedById));

        ticket.setStatus(Status.valueOf(request.getStatus().toUpperCase()));
        ticket.setUpdatedAt(LocalDateTime.now());

        if (ticket.getStatus() == Status.CLOSED) {
            ticket.setClosedAt(LocalDateTime.now());
        }

        Ticket updated = ticketRepository.save(ticket);

        TicketActionLog actionLog = TicketActionLog.builder()
                .ticket(updated)
                .updatedBy(updatedBy)
                .status(updated.getStatus())
                .actionNote(request.getActionNote())
                .attachmentUrl(request.getAttachmentUrl())
                .actionTime(LocalDateTime.now())
                .build();
        ticketActionLogRepository.save(actionLog);

        return mapToDTO(updated);
    }

    private TicketDTO mapToDTO(Ticket ticket) {
        return TicketDTO.builder()
                .ticketId(ticket.getTicketId())
                .createdById(ticket.getCreatedBy().getUserId())
                .issueDescription(ticket.getIssueDescription())
                .status(ticket.getStatus().name())
                .severity(ticket.getSeverity().name())
                .priority(ticket.getPriority().name())
                .issueCategoryId(ticket.getIssueCategory().getCategoryId())
                .slaId(ticket.getSla().getSlaId())
                .assignedToId(ticket.getAssignedTo() != null ? ticket.getAssignedTo().getUserId() : null)
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .slaDeadline(ticket.getSlaDeadline())
                .closedAt(ticket.getClosedAt())
                .location(ticket.getLocation()) // ✅ NEW
                .build();
    }
}
