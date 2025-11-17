package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIClassificationDTO {
    private Long aiClassificationId;
    private Long ticketId;
    private String categoryLabel;
    private Double confidenceScore;
    private Boolean agentApproved;
}
