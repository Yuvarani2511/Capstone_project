package com.example.demo.dto;

import lombok.Data;

@Data
public class UpdateTicketStatusRequestDTO {
    private String status;
    private String actionNote;
    private String attachmentUrl;
}
