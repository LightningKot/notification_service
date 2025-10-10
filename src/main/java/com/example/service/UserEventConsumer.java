package com.example.service;

import com.example.color_mode.ConsoleColors;
import com.example.event.MyEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class UserEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(UserEventConsumer.class);

    @Autowired
    private EmailService emailService;

    @KafkaListener(topics = "my_user-events", groupId = "notification-service")
    public void consumeUserEvent(MyEvent event) {
        logger.info(ConsoleColors.YELLOW_BOLD + "[+] Получено новое событие от пользователя: {}", event +ConsoleColors.RESET);
        try {
            switch (event.getEventType()) {
                case "USER_CREATED":
                    emailService.sendUserCreatedEmail(event.getEmail(),event.getEmail());
                    logger.info(ConsoleColors.CYAN + "[ ] Welcome email sent to: {}", event.getEmail() + ConsoleColors.RESET);
                    break;
                case "USER_DELETED":
//                    emailService.sendGoodbyeEmail(event.getEmail(), event.getUsername());
                    logger.info(ConsoleColors.CYAN + "[...] Goodbye email sent to: {}", event.getEmail() + ConsoleColors.RESET);
                    break;
                default:
                    logger.warn(ConsoleColors.YELLOW + "[!] Unknown event type: {}", event.getEventType() + ConsoleColors.RESET);
            }
        } catch (Exception e) {
            logger.error(ConsoleColors.RED + "[-] Error processing user event: {} Exception: {}", event, e + ConsoleColors.RESET);
        }
    }
}