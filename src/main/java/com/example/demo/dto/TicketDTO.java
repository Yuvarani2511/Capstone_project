package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketDTO {
    private Long ticketId;
    private Long createdById;
    private String issueDescription;
    private String status;     // Enum as String
    private String severity;   // Enum as String
    private String priority;   // Enum as String
    private Long issueCategoryId;
    private Long slaId;
    private Long assignedToId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime slaDeadline;
    private LocalDateTime closedAt;
    private String location; 

}
