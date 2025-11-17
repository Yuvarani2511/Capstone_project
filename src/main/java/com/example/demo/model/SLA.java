package com.example.demo.model;

import com.example.demo.model.enums.*;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SLA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long slaId;

    @Enumerated(EnumType.STRING)
    private Severity severity;

    @Enumerated(EnumType.STRING)
    private Priority priority;

    private Integer timeLimitHr;

    @OneToMany(mappedBy = "sla")
    private List<Ticket> tickets;
}
