package com.example.dto;

public class EmailResponse {
    private String message;
    private boolean success;
    private String email;

    public EmailResponse() {}

    public EmailResponse(String message, boolean success) {
        this.message = message;
        this.success = success;
    }

    public EmailResponse(String message, boolean success, String email) {
        this.message = message;
        this.success = success;
        this.email = email;
    }

    // Getters and Setters
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}