package com.example.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.site.url:http://localhost:8084}")
    private String siteUrl;

    /**
     * Отправка email при создании пользователя
     */
    public void sendUserCreatedEmail(String toEmail, String username) {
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

        sendEmail(toEmail, subject, text);
        logger.info("✅ Welcome email sent to: {}", toEmail);
    }

    /**
     * Отправка email при удалении пользователя
     */
    public void sendUserDeletedEmail(String toEmail, String username) {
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

        sendEmail(toEmail, subject, text);
        logger.info("🔴 Goodbye email sent to: {}", toEmail);
    }

    /**
     * Общий метод отправки email
     */
    public void sendEmail(String toEmail, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(text);

            mailSender.send(message);
            logger.debug("Email successfully sent to: {}", toEmail);

        } catch (Exception e) {
            logger.error("❌ Failed to send email to: {}. Error: {}", toEmail, e.getMessage());
            throw new RuntimeException("Failed to send email to: " + toEmail, e);
        }
    }

    public static class EmailSendingException extends RuntimeException {
        public EmailSendingException(String message) {
            super(message);
        }

        public EmailSendingException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}