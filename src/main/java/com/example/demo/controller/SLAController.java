package com.example.demo.controller;

import com.example.demo.dto.SLARequestDTO;
import com.example.demo.service.SLAService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sla")
public class SLAController {

    @Autowired
    private SLAService slaService;

    @Operation(summary = "Create or update SLA")
    @PreAuthorize("hasRole('MANAGER')")
    @PostMapping
    public ResponseEntity<SLARequestDTO> createOrUpdateSLA(@RequestBody SLARequestDTO dto) {
        return ResponseEntity.ok(slaService.createOrUpdate(dto));
    }

    @Operation(summary = "List all SLAs")
    @GetMapping
    public ResponseEntity<List<SLARequestDTO>> getAllSLAs() {
        return ResponseEntity.ok(slaService.getAll());
    }
}
