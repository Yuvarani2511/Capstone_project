package com.example.demo.controller;

import com.example.demo.dto.IssueCategoryDTO;
import com.example.demo.service.IssueCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/issue-categories")
public class IssueCategoryController {

    @Autowired
    private IssueCategoryService issueCategoryService;

    @Operation(summary = "Create issue category")
    @PreAuthorize("hasAnyRole('AGENT', 'ENGINEER', 'MANAGER')")
    @PostMapping
    public ResponseEntity<IssueCategoryDTO> createCategory(@RequestBody IssueCategoryDTO dto) {
        return ResponseEntity.ok(issueCategoryService.createCategory(dto));
    }

    @Operation(summary = "List all issue categories")
    @PreAuthorize("hasAnyRole('AGENT', 'ENGINEER', 'MANAGER')")
    @GetMapping
    public ResponseEntity<List<IssueCategoryDTO>> getAllCategories() {
        return ResponseEntity.ok(issueCategoryService.getAllCategories());
    }
}
