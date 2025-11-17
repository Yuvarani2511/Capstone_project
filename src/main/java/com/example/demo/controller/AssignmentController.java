package com.example.demo.controller;

import com.example.demo.dto.AssignmentDTO;
import com.example.demo.dto.TicketDTO;
import com.example.demo.dto.AssignTicketRequestDTO;
import com.example.demo.service.AssignmentService;
import com.example.demo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final UserService userService;

    @Operation(summary = "Assign ticket to engineer - Agent and Manager only")
    @PreAuthorize("hasAnyRole('AGENT', 'MANAGER')")
    @PostMapping
    public ResponseEntity<AssignmentDTO> assignTicket(@RequestBody AssignTicketRequestDTO request) {
        // Get authenticated user (manager) who is assigning
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        Long assignedById = userService.getUserIdByEmail(email);
        
        AssignmentDTO assignment = assignmentService.assignTicket(request, assignedById);
        return ResponseEntity.ok(assignment);
    }
    
    @Operation(summary = "Reassign ticket to a different engineer - Manager only")
    @PreAuthorize("hasRole('MANAGER')")
    @PatchMapping("/tickets/{ticketId}/reassign")
    public ResponseEntity<TicketDTO> reassignTicket(
            @PathVariable Long ticketId,
            @RequestParam Long newAssignedToId) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String managerEmail = authentication.getName();
        Long managerId = userService.getUserIdByEmail(managerEmail);

        TicketDTO updatedTicket = assignmentService.reassignTicket(ticketId, newAssignedToId, managerId);
        return ResponseEntity.ok(updatedTicket);
    }
}
