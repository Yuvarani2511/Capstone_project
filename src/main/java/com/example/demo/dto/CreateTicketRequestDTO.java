package com.example.demo.dto;

import lombok.Data;

@Data
public class CreateTicketRequestDTO {
    private String issueDescription;
    private String severity;         // e.g., "HIGH", "MEDIUM", "LOW"
    private String priority;         // e.g., "HIGH", "MEDIUM", "LOW"
    private Long issueCategoryId;
    private String location; 
}
