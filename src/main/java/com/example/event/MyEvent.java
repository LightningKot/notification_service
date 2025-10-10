package com.example.event;

import java.time.LocalDateTime;
import java.util.Objects;

public class MyEvent {
    private String email;
    private String eventType;
    private Long userId;
    private LocalDateTime timestamp;
    private String username;

    // Конструкторы
    public MyEvent() {
        this.timestamp = LocalDateTime.now();
    }

    public MyEvent(String email, String eventType, Long userId) {
        this();
        this.email = email;
        this.eventType = eventType;
        this.userId = userId;
    }

    public MyEvent(String email, String eventType, Long userId, String username) {
        this();
        this.email = email;
        this.eventType = eventType;
        this.userId = userId;
        this.username = username;
    }

    // Getters and Setters
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    @Override
    public String toString() {
        return "MyEvent{" +
                "email='" + email + '\'' +
                ", eventType='" + eventType + '\'' +
                ", userId=" + userId +
                ", username='" + username + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MyEvent myEvent = (MyEvent) o;
        return Objects.equals(email, myEvent.email) &&
                Objects.equals(eventType, myEvent.eventType) &&
                Objects.equals(userId, myEvent.userId) &&
                Objects.equals(username, myEvent.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email, eventType, userId, username);
    }
}