package com.example.controller;

import com.example.dto.EmailResponse;
import com.example.service.UserEventProducer;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.ResponseEntity;
import com.example.dto.EmailRequest;
import com.example.service.EmailService;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @Autowired
    private UserEventProducer userEventProducer;
    @Autowired
    private EmailService emailService;

    @PostMapping("/send-mail")
    public ResponseEntity<String> sendEmail(@Valid @RequestBody EmailRequest emailRequest) {
        emailService.sendEmail(emailRequest.getTo(), emailRequest.getSubject(), emailRequest.getMessage());
        return ResponseEntity.ok("Email sent successfully");
    }

    @PostMapping("/user-created")
    public String testUserCreated(
            @RequestParam String email,
            @RequestParam String username,
            @RequestParam Long userId) {

        userEventProducer.sendUserCreated(email, username, userId);
        return "User created event sent for: " + username + " (ID: " + userId + ")";
    }

    @PostMapping("/user-deleted")
    public String testUserDeleted(
            @RequestParam String email,
            @RequestParam String username,
            @RequestParam Long userId) {

        userEventProducer.sendUserDeleted(email, username, userId);
        return "User deleted event sent for: " + username + " (ID: " + userId + ")";
    }

    @PostMapping("/user-updated")
    public String testUserUpdated(
            @RequestParam String email,
            @RequestParam String username,
            @RequestParam Long userId) {

        userEventProducer.sendUserUpdated(email, username, userId);
        return "User updated event sent for: " + username + " (ID: " + userId + ")";
    }

    @GetMapping("/health")
    public String health() {
        return "Notification service is running!";
    }
}