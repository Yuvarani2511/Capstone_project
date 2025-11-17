package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIClassification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long aiClassificationId;

    @OneToOne
    @JoinColumn(name = "ticket_id")
    private Ticket ticket;

    private String categoryLabel;

    private Double confidenceScore;

    private Boolean agentApproved;
}
