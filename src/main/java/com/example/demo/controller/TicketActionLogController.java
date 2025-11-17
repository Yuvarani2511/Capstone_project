package com.example.demo.controller;

import com.example.demo.dto.TicketActionLogDTO;
import com.example.demo.service.TicketActionLogService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ticket-logs")
public class TicketActionLogController {

    @Autowired
    private TicketActionLogService logService;

    @Operation(summary = "Get action logs for ticket")
    @GetMapping("/{ticketId}")
    public ResponseEntity<List<TicketActionLogDTO>> getLogsByTicket(@PathVariable Long ticketId) {
        return ResponseEntity.ok(logService.getLogsForTicket(ticketId));
    }
}
