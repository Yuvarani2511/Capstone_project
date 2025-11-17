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
public class TicketActionLogDTO {
    private Long actionId;
    private Long ticketId;
    private Long updatedById;
    private String status;
    private String actionNote;
    private String attachmentUrl;
    private LocalDateTime actionTime;
}
