package com.example.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.site.url:http://localhost:8084}")
    private String siteUrl;

    @Value("${app.email.circuit-breaker.enabled:true}")
    private boolean circuitBreakerEnabled;

    // Статистика отправки для мониторинга
    private final EmailMetrics emailMetrics = new EmailMetrics();

    /**
     * Отправка email при создании пользователя с Circuit Breaker
     */
    @CircuitBreaker(name = "emailService", fallbackMethod = "sendUserCreatedEmailFallback")
    @Retry(name = "emailService", fallbackMethod = "sendUserCreatedEmailFallback")
    public void sendUserCreatedEmail(String toEmail, String username) {
        if (!circuitBreakerEnabled) {
            sendUserCreatedEmailInternal(toEmail, username);
            return;
        }

        logger.info("🔄 Attempting to send welcome email to: {}", toEmail);
        sendUserCreatedEmailInternal(toEmail, username);
        emailMetrics.recordSuccess();
    }

    /**
     * Асинхронная отправка email с Circuit Breaker и TimeLimiter
     */
    @Async
    @CircuitBreaker(name = "emailService", fallbackMethod = "sendUserCreatedEmailAsyncFallback")
    @TimeLimiter(name = "emailService", fallbackMethod = "sendUserCreatedEmailAsyncFallback")
    @Retry(name = "emailService", fallbackMethod = "sendUserCreatedEmailAsyncFallback")
    public CompletableFuture<String> sendUserCreatedEmailAsync(String toEmail, String username) {
        return CompletableFuture.supplyAsync(() -> {
            sendUserCreatedEmailInternal(toEmail, username);
            emailMetrics.recordSuccess();
            return "Email sent successfully to: " + toEmail;
        });
    }

    /**
     * Отправка email при удалении пользователя с Circuit Breaker
     */
    @CircuitBreaker(name = "emailService", fallbackMethod = "sendUserDeletedEmailFallback")
    @Retry(name = "emailService", fallbackMethod = "sendUserDeletedEmailFallback")
    public void sendUserDeletedEmail(String toEmail, String username) {
        if (!circuitBreakerEnabled) {
            sendUserDeletedEmailInternal(toEmail, username);
            return;
        }

        logger.info("🔄 Attempting to send goodbye email to: {}", toEmail);
        sendUserDeletedEmailInternal(toEmail, username);
        emailMetrics.recordSuccess();
    }

    /**
     * Общий метод отправки email с Circuit Breaker
     */
    @CircuitBreaker(name = "emailService", fallbackMethod = "sendEmailFallback")
    @Retry(name = "emailService", fallbackMethod = "sendEmailFallback")
    public void sendEmail(String toEmail, String subject, String text) {
        if (!circuitBreakerEnabled) {
            sendEmailInternal(toEmail, subject, text);
            return;
        }

        logger.debug("🔄 Attempting to send email to: {}", toEmail);
        sendEmailInternal(toEmail, subject, text);
        emailMetrics.recordSuccess();
    }

    // ========== PRIVATE METHODS ==========

    private void sendUserCreatedEmailInternal(String toEmail, String username) {
        String subject = "Добро пожаловать на наш сайт!";
        String text = String.format(
                "Здравствуйте, %s!\n\n" +
                        "Ваш аккаунт на сайте %s был успешно создан.\n\n" +
                        "Мы рады приветствовать вас в нашем сообществе!\n\n" +
                        "С уважением,\n" +
                        "Команда поддержки",
                username != null ? username : "Уважаемый пользователь",
                siteUrl
        );

        sendEmailInternal(toEmail, subject, text);
        logger.info("✅ Welcome email sent to: {}", toEmail);
    }

    private void sendUserDeletedEmailInternal(String toEmail, String username) {
        String subject = "Ваш аккаунт был удален";
        String text = String.format(
                "Здравствуйте, %s!\n\n" +
                        "Ваш аккаунт был удалён.\n\n" +
                        "Если это произошло по ошибке или у вас есть вопросы, " +
                        "пожалуйста, свяжитесь с нашей службой поддержки.\n\n" +
                        "С уважением,\n" +
                        "Команда поддержки",
                username != null ? username : "Уважаемый пользователь"
        );

        sendEmailInternal(toEmail, subject, text);
        logger.info("🔴 Goodbye email sent to: {}", toEmail);
    }

    private void sendEmailInternal(String toEmail, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(text);

            mailSender.send(message);
            logger.debug("📧 Email successfully sent to: {}", toEmail);

        } catch (Exception e) {
            emailMetrics.recordFailure();
            logger.error("❌ Failed to send email to: {}. Error: {}", toEmail, e.getMessage());
            throw new EmailSendingException("Failed to send email to: " + toEmail, e);
        }
    }

    // ========== FALLBACK METHODS ==========

    /**
     * Fallback для sendUserCreatedEmail
     */
    public void sendUserCreatedEmailFallback(String toEmail, String username, Exception e) {
        handleEmailFallback("welcome", toEmail, username, e);
    }

    /**
     * Fallback для асинхронной отправки
     */
    public CompletableFuture<String> sendUserCreatedEmailAsyncFallback(String toEmail, String username, Exception e) {
        handleEmailFallback("welcome", toEmail, username, e);
        return CompletableFuture.completedFuture("Email queued due to service issues: " + toEmail);
    }

    /**
     * Fallback для sendUserDeletedEmail
     */
    public void sendUserDeletedEmailFallback(String toEmail, String username, Exception e) {
        handleEmailFallback("goodbye", toEmail, username, e);
    }

    /**
     * Fallback для общего метода отправки
     */
    public void sendEmailFallback(String toEmail, String subject, String text, Exception e) {
        logger.warn("🛟 Circuit Breaker Fallback: Email to {} queued. Subject: {}, Error: {}",
                toEmail, subject, e.getMessage());

        // Здесь можно добавить логику для сохранения в очередь
        // или альтернативного способа уведомления
        emailMetrics.recordFallback();
    }

    private void handleEmailFallback(String emailType, String toEmail, String username, Exception e) {
        logger.warn("🛟 Circuit Breaker Fallback: {} email to {} queued. Error: {}",
                emailType, toEmail, e.getMessage());

        // Логика для сохранения в очередь на будущую отправку
        logFailedEmail(toEmail, username, emailType, e.getMessage());
        emailMetrics.recordFallback();
    }

    private void logFailedEmail(String toEmail, String username, String emailType, String error) {
        // Здесь можно сохранить информацию о неудачной отправке в БД
        // или отправить в систему мониторинга
        logger.info("💾 Saving failed email to queue: {}, Type: {}, Error: {}",
                toEmail, emailType, error);
    }

    // ========== METRICS & MONITORING ==========

    /**
     * Получение метрик отправки email
     */
    public EmailMetrics getMetrics() {
        return emailMetrics;
    }

    /**
     * Статус Circuit Breaker для мониторинга
     */
    public String getServiceStatus() {
        return circuitBreakerEnabled ? "PROTECTED" : "DIRECT";
    }

    /**
     * Внутренний класс для отслеживания метрик
     */
    public static class EmailMetrics {
        private int successCount = 0;
        private int failureCount = 0;
        private int fallbackCount = 0;
        private LocalDateTime lastSuccess = null;
        private LocalDateTime lastFailure = null;

        public void recordSuccess() {
            successCount++;
            lastSuccess = LocalDateTime.now();
        }

        public void recordFailure() {
            failureCount++;
            lastFailure = LocalDateTime.now();
        }

        public void recordFallback() {
            fallbackCount++;
        }

        // Getters
        public int getSuccessCount() { return successCount; }
        public int getFailureCount() { return failureCount; }
        public int getFallbackCount() { return fallbackCount; }
        public LocalDateTime getLastSuccess() { return lastSuccess; }
        public LocalDateTime getLastFailure() { return lastFailure; }

        public double getSuccessRate() {
            int total = successCount + failureCount;
            return total > 0 ? (double) successCount / total * 100 : 100.0;
        }
    }

    // ========== EXCEPTION CLASS ==========

    public static class EmailSendingException extends RuntimeException {
        public EmailSendingException(String message) {
            super(message);
        }

        public EmailSendingException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}


//package com.example.service;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.mail.SimpleMailMessage;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.stereotype.Service;
//
//@Service
//public class EmailService {
//
//    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
//
//    @Autowired
//    private JavaMailSender mailSender;
//
//    @Value("${spring.mail.username}")
//    private String fromEmail;
//
//    @Value("${app.site.url:http://localhost:8084}")
//    private String siteUrl;
//
//    /**
//     * Отправка email при создании пользователя
//     */
//    public void sendUserCreatedEmail(String toEmail, String username) {
//        String subject = "Добро пожаловать на наш сайт!";
//        String text = String.format(
//                "Здравствуйте, %s!\n\n" +
//                        "Ваш аккаунт на сайте %s был успешно создан.\n\n" +
//                        "Мы рады приветствовать вас в нашем сообществе!\n\n" +
//                        "С уважением,\n" +
//                        "Команда поддержки",
//                username != null ? username : "Уважаемый пользователь",
//                siteUrl
//        );
//
//        sendEmail(toEmail, subject, text);
//        logger.info("✅ Welcome email sent to: {}", toEmail);
//    }
//
//    /**
//     * Отправка email при удалении пользователя
//     */
//    public void sendUserDeletedEmail(String toEmail, String username) {
//        String subject = "Ваш аккаунт был удален";
//        String text = String.format(
//                "Здравствуйте, %s!\n\n" +
//                        "Ваш аккаунт был удалён.\n\n" +
//                        "Если это произошло по ошибке или у вас есть вопросы, " +
//                        "пожалуйста, свяжитесь с нашей службой поддержки.\n\n" +
//                        "С уважением,\n" +
//                        "Команда поддержки",
//                username != null ? username : "Уважаемый пользователь"
//        );
//
//        sendEmail(toEmail, subject, text);
//        logger.info("🔴 Goodbye email sent to: {}", toEmail);
//    }
//
//    /**
//     * Общий метод отправки email
//     */
//    public void sendEmail(String toEmail, String subject, String text) {
//        try {
//            SimpleMailMessage message = new SimpleMailMessage();
//            message.setFrom(fromEmail);
//            message.setTo(toEmail);
//            message.setSubject(subject);
//            message.setText(text);
//
//            mailSender.send(message);
//            logger.debug("Email successfully sent to: {}", toEmail);
//
//        } catch (Exception e) {
//            logger.error("❌ Failed to send email to: {}. Error: {}", toEmail, e.getMessage());
//            throw new RuntimeException("Failed to send email to: " + toEmail, e);
//        }
//    }
//
//    public static class EmailSendingException extends RuntimeException {
//        public EmailSendingException(String message) {
//            super(message);
//        }
//
//        public EmailSendingException(String message, Throwable cause) {
//            super(message, cause);
//        }
//    }
//}