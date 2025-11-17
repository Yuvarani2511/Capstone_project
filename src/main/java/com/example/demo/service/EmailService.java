package com.example.demo.service;

import com.example.demo.model.Ticket;
import com.example.demo.model.User;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendTicketCreationEmail(Ticket ticket) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(ticket.getCreatedBy().getEmail());
        message.setSubject("Your Network Ticket Has Been Created: Ticket ID " + ticket.getTicketId());

        StringBuilder mailBody = new StringBuilder();
        mailBody.append("Dear ").append(ticket.getCreatedBy().getName()).append(",\n\n");
        mailBody.append("Your ticket has been created successfully with the following details:\n\n");
        mailBody.append("Ticket ID: ").append(ticket.getTicketId()).append("\n");
        mailBody.append("Issue Description: ").append(ticket.getIssueDescription()).append("\n");
        mailBody.append("Status: ").append(ticket.getStatus().name()).append("\n");
        mailBody.append("Severity: ").append(ticket.getSeverity().name()).append("\n");
        mailBody.append("Priority: ").append(ticket.getPriority().name()).append("\n");
        mailBody.append("Issue Category: ").append(ticket.getIssueCategory().getCategoryName()).append("\n");
        mailBody.append("SLA Time Limit (hours): ").append(ticket.getSla().getTimeLimitHr()).append("\n");
        mailBody.append("\nWe will work to resolve your issue as per the SLA.\n\n");
        mailBody.append("Thank you for your patience.\n");
        mailBody.append("Support Team");

        message.setText(mailBody.toString());
        mailSender.send(message);
    }
    
    public void sendTicketAssignmentEmail(Ticket ticket, User assignedTo, User assignedBy) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(assignedTo.getEmail());
        message.setSubject("You have been assigned Ticket ID " + ticket.getTicketId());

        StringBuilder mailBody = new StringBuilder();
        mailBody.append("Dear ").append(assignedTo.getName()).append(",\n\n");
        mailBody.append("You have been assigned a new ticket. Details are as follows:\n\n");
        mailBody.append("Ticket ID: ").append(ticket.getTicketId()).append("\n");
        mailBody.append("Issue Description: ").append(ticket.getIssueDescription()).append("\n");
        mailBody.append("Status: ").append(ticket.getStatus().name()).append("\n");
        mailBody.append("Severity: ").append(ticket.getSeverity().name()).append("\n");
        mailBody.append("Priority: ").append(ticket.getPriority().name()).append("\n");
        mailBody.append("Issue Category: ").append(ticket.getIssueCategory().getCategoryName()).append("\n");
        mailBody.append("SLA Time Limit (hours): ").append(ticket.getSla().getTimeLimitHr()).append("\n");
        mailBody.append("Assigned By: ").append(assignedBy.getName()).append(" (").append(assignedBy.getEmail()).append(")\n");
        mailBody.append("\nPlease address this issue as per SLA guidelines.\n\n");
        mailBody.append("Support Team");

        message.setText(mailBody.toString());
        mailSender.send(message);
    }
}
