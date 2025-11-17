package com.example.demo.dto;

import lombok.Data;

@Data
public class AssignTicketRequestDTO {
    private Long ticketId;
    private Long assignedToId; 
}
