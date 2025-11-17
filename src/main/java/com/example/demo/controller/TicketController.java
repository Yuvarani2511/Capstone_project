package com.example.demo.controller;

import com.example.demo.dto.CreateTicketRequestDTO;
import com.example.demo.dto.TicketDTO;
import com.example.demo.dto.UpdateTicketStatusRequestDTO;
import com.example.demo.service.TicketService;
import com.example.demo.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;
    private final UserService userService;

    @Operation(summary = "Create a new ticket")
    @PreAuthorize("hasAnyRole('AGENT', 'CUSTOMER')")
    @PostMapping
    public ResponseEntity<TicketDTO> createTicket(@RequestBody CreateTicketRequestDTO request) {
        // Get the authenticated user's email from security context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        Long userId = userService.getUserIdByEmail(email);
        
        TicketDTO createdTicket = ticketService.createTicket(request, userId);
        return ResponseEntity.ok(createdTicket);
    }

    @Operation(summary = "Get ticket by ID")
    @GetMapping("/{id}")
    public ResponseEntity<TicketDTO> getTicketById(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.getTicketById(id));
    }

    @Operation(summary = "Get all tickets")
    @PreAuthorize("hasAnyRole('AGENT', 'MANAGER')")
    @GetMapping
    public ResponseEntity<List<TicketDTO>> getAllTickets() {
        return ResponseEntity.ok(ticketService.getAllTickets());
    }

    @Operation(summary = "Update ticket status with comment")
    @PreAuthorize("hasAnyRole('AGENT', 'ENGINEER', 'MANAGER')")
    @PatchMapping("/{id}/status")
    public ResponseEntity<TicketDTO> updateStatus(
            @PathVariable Long id, 
            @RequestBody UpdateTicketStatusRequestDTO request) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        Long updatedById = userService.getUserIdByEmail(email);

        return ResponseEntity.ok(ticketService.updateStatus(id, request, updatedById));
    }

    @Operation(summary = "Reopen a ticket - Customer only")
    @PreAuthorize("hasRole('CUSTOMER')")
    @PatchMapping("/{id}/reopen")
    public ResponseEntity<TicketDTO> reopenTicket(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        Long userId = userService.getUserIdByEmail(email);

        TicketDTO reopenedTicket = ticketService.reopenTicket(id, userId);
        return ResponseEntity.ok(reopenedTicket);
    }

    @Operation(summary = "Get all tickets assigned to the engineer")
    @PreAuthorize("hasRole('ENGINEER')")
    @GetMapping("/assigned")
    public ResponseEntity<List<TicketDTO>> getAssignedTickets() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        Long engineerId = userService.getUserIdByEmail(email);

        List<TicketDTO> assignedTickets = ticketService.getTicketsByEngineer(engineerId);
        return ResponseEntity.ok(assignedTickets);
    }
    
    @Operation(summary = "Get all tickets created by the authenticated customer")
    @GetMapping("/own")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<TicketDTO>> getOwnTickets() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        Long customerId = userService.getUserIdByEmail(email);

        List<TicketDTO> ownTickets = ticketService.getTicketsByCustomer(customerId);
        return ResponseEntity.ok(ownTickets);
    }

}
