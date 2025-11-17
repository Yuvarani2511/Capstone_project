package com.example.demo.service;

import com.example.demo.dto.AssignTicketRequestDTO;
import com.example.demo.dto.AssignmentDTO;
import com.example.demo.dto.TicketDTO;
import com.example.demo.exception.ApiException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.*;
import com.example.demo.model.enums.Role;
import com.example.demo.model.enums.Status;
import com.example.demo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TicketActionLogRepository ticketActionLogRepository;
    private final EmailService emailService;

    // Initial assignment when ticket is assigned first time
    @Transactional
    public AssignmentDTO assignTicket(AssignTicketRequestDTO dto, Long assignedById) {
        Ticket ticket = ticketRepository.findById(dto.getTicketId())
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", dto.getTicketId()));

        User assignedTo = userRepository.findById(dto.getAssignedToId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", dto.getAssignedToId()));

        if (assignedTo.getRole() != Role.ENGINEER) {
            throw new ApiException("Tickets can only be assigned to users with ENGINEER role", 400);
        }

        User assignedBy = userRepository.findById(assignedById)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", assignedById));

        // Update ticket assignedTo, status, updatedAt
        ticket.setAssignedTo(assignedTo);
        ticket.setStatus(Status.ASSIGNED);
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketRepository.save(ticket);

        // Audit log
        TicketActionLog actionLog = TicketActionLog.builder()
                .ticket(ticket)
                .updatedBy(assignedBy)
                .status(Status.ASSIGNED)
                .actionNote("Ticket assigned to engineer: " + assignedTo.getName())
                .actionTime(LocalDateTime.now())
                .build();
        ticketActionLogRepository.save(actionLog);

        // Notify engineer
        emailService.sendTicketAssignmentEmail(ticket, assignedTo, assignedBy);

        // Save assignment record
        Assignment assignment = Assignment.builder()
                .ticket(ticket)
                .assignedTo(assignedTo)
                .assignedBy(assignedBy)
                .assignedAt(LocalDateTime.now())
                .build();
        Assignment saved = assignmentRepository.save(assignment);

        return mapToDTO(saved);
    }

    // Reassignment logic with SLA timer restart
    @Transactional
    public TicketDTO reassignTicket(Long ticketId, Long newAssignedToId, Long managerId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId));

        User newAssignedTo = userRepository.findById(newAssignedToId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", newAssignedToId));

        if (newAssignedTo.getRole() != Role.ENGINEER) {
            throw new ApiException("Tickets can only be assigned to engineers", 400);
        }

        User manager = userRepository.findById(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", managerId));

        // Restart SLA timer
        SLA sla = ticket.getSla();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime newSlaDeadline = now.plusHours(sla.getTimeLimitHr());

        // Update ticket
        ticket.setAssignedTo(newAssignedTo);
        ticket.setStatus(Status.ASSIGNED);
        ticket.setSlaDeadline(newSlaDeadline);
        ticket.setUpdatedAt(now);
        ticketRepository.save(ticket);

        // Log reassignment
        TicketActionLog actionLog = TicketActionLog.builder()
                .ticket(ticket)
                .updatedBy(manager)
                .status(Status.ASSIGNED)
                .actionNote("Reassigned to engineer: " + newAssignedTo.getName() + ". SLA timer restarted.")
                .actionTime(now)
                .build();
        ticketActionLogRepository.save(actionLog);

        // Notify engineer
        emailService.sendTicketAssignmentEmail(ticket, newAssignedTo, manager);

        // Optionally create a new assignment record or update existing
        Assignment assignment = Assignment.builder()
                .ticket(ticket)
                .assignedTo(newAssignedTo)
                .assignedBy(manager)
                .assignedAt(now)
                .build();
        assignmentRepository.save(assignment);

        return mapToDTO(ticket);
    }

    private AssignmentDTO mapToDTO(Assignment assignment) {
        return AssignmentDTO.builder()
                .assignmentId(assignment.getAssignmentId())
                .ticketId(assignment.getTicket().getTicketId())
                .assignedToId(assignment.getAssignedTo().getUserId())
                .assignedById(assignment.getAssignedBy().getUserId())
                .assignedAt(assignment.getAssignedAt())
                .build();
    }

    private TicketDTO mapToDTO(Ticket ticket) {
        return TicketDTO.builder()
                .ticketId(ticket.getTicketId())
                .issueDescription(ticket.getIssueDescription())
                .status(ticket.getStatus().name())
                .severity(ticket.getSeverity().name())
                .priority(ticket.getPriority().name())
                .issueCategoryId(ticket.getIssueCategory().getCategoryId())
                .slaId(ticket.getSla() != null ? ticket.getSla().getSlaId() : null)
                .assignedToId(ticket.getAssignedTo() != null ? ticket.getAssignedTo().getUserId() : null)
                .createdById(ticket.getCreatedBy().getUserId())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .slaDeadline(ticket.getSlaDeadline())
                .closedAt(ticket.getClosedAt())
                .build();
    }
}
