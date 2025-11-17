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
public class FeedbackDTO {
    private Long feedbackId;
    private Long ticketId;
    private Integer rating;  // 1 to 5 stars
    private String comment;
    private LocalDateTime feedbackTime;
}
