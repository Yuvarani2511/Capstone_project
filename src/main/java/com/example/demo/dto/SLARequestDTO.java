package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SLARequestDTO {
    private Long slaId;
    private String severity; // Enum as String
    private String priority; // Enum as String
    private Integer timeLimitHr;  // Time limit in hours
}
