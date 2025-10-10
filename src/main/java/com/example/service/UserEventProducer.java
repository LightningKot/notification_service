package com.example.service;

import com.example.event.MyEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

import com.example.color_mode.ConsoleColors;

@Service
public class UserEventProducer {

    private static final Logger logger = LoggerFactory.getLogger(UserEventProducer.class);
    private static final String USER_TOPIC = "my_user-events";

    @Autowired
    private KafkaTemplate<String, MyEvent> kafkaTemplate;

    public void sendUserEvent(MyEvent userEvent) {
        logger.info(ConsoleColors.BLUE + "Sending user event: {}", userEvent + ConsoleColors.RESET);

        CompletableFuture<SendResult<String, MyEvent>> future =
                kafkaTemplate.send(USER_TOPIC, userEvent);

        future.whenComplete((result, exception) -> {
            if (exception == null) {
                logger.info(ConsoleColors.GREEN + "[+] Event sent successfully: {} to topic {}",
                        userEvent, result.getRecordMetadata().topic() + ConsoleColors.RESET);
            } else {
                logger.error(ConsoleColors.RED +"Failed to send event: {} catch exception:{}", userEvent, exception + ConsoleColors.RESET);
            }
        });
    }

    public void sendUserCreated(String email, String username, Long userId) {
        MyEvent event = new MyEvent(email, "USER_CREATED", userId, username);
        sendUserEvent(event);
    }

    public void sendUserDeleted(String email, String username, Long userId) {
        MyEvent event = new MyEvent(email, "USER_DELETED", userId, username);
        sendUserEvent(event);
    }

    public void sendUserUpdated(String email, String username, Long userId) {
        MyEvent event = new MyEvent(email, "USER_UPDATED", userId, username);
        sendUserEvent(event);
    }
}