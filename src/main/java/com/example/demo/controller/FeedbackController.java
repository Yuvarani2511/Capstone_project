package com.example.demo.controller;

import com.example.demo.dto.FeedbackDTO;
import com.example.demo.service.FeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;
    
    @Operation(summary = "Get all feedbacks - Agent, Engineer, Manager only")
    @PreAuthorize("hasAnyRole('AGENT', 'ENGINEER', 'MANAGER')")
    @GetMapping()
    public ResponseEntity<List<FeedbackDTO>> getAllFeedbacks() {
        return ResponseEntity.ok(feedbackService.getAllFeedbacks());
    }
    
    @Operation(summary = "Get feedback for a ticket - Agent, Engineer, Manager only")
    @PreAuthorize("hasAnyRole('AGENT', 'ENGINEER', 'MANAGER')")
    @GetMapping("/ticket/{ticketId}")
    public ResponseEntity<List<FeedbackDTO>> getFeedbackForTicket(@PathVariable Long ticketId) {
        return ResponseEntity.ok(feedbackService.getFeedbackForTicket(ticketId));
    }

    @Operation(summary = "Submit feedback for a ticket - Customer only")
    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping
    public ResponseEntity<FeedbackDTO> submitFeedback(@RequestBody FeedbackDTO feedbackDTO) {
        FeedbackDTO saved = feedbackService.submitFeedback(feedbackDTO);
        return ResponseEntity.ok(saved);
    }
    


}
