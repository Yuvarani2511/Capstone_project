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
public class AssignmentDTO {
    private Long assignmentId;
    private Long ticketId;
    private Long assignedToId;
    private Long assignedById;
    private LocalDateTime assignedAt;
}
