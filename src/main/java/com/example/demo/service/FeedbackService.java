package com.example.demo.service;

import com.example.demo.dto.FeedbackDTO;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Feedback;
import com.example.demo.model.Ticket;
import com.example.demo.repository.FeedbackRepository;
import com.example.demo.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final TicketRepository ticketRepository;

    public FeedbackDTO submitFeedback(FeedbackDTO dto) {
        Ticket ticket = ticketRepository.findById(dto.getTicketId())
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", dto.getTicketId()));

        Feedback feedback = Feedback.builder()
                .ticket(ticket)
                .rating(dto.getRating())
                .comment(dto.getComment())
                .feedbackTime(LocalDateTime.now())
                .build();

        Feedback saved = feedbackRepository.save(feedback);
        return mapToDTO(saved);
    }

    public List<FeedbackDTO> getAllFeedbacks() {
        List<Feedback> feedbackList = feedbackRepository.findAll();
        return feedbackList.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<FeedbackDTO> getFeedbackForTicket(Long ticketId) {
        return feedbackRepository.findByTicketTicketId(ticketId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private FeedbackDTO mapToDTO(Feedback feedback) {
        return FeedbackDTO.builder()
                .feedbackId(feedback.getFeedbackId())
                .ticketId(feedback.getTicket().getTicketId())
                .rating(feedback.getRating())
                .comment(feedback.getComment())
                .feedbackTime(feedback.getFeedbackTime())
                .build();
    }
}
