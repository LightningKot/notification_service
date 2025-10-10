package integrity_test;

import com.example.Main;
import com.example.dto.EmailRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest(
        classes = Main.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
public class EmailControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @MockBean
    private com.example.service.UserEventProducer userEventProducer;

    @MockBean
    private com.example.service.EmailService emailService;

    @Test
    void sendEmail_WithValidJson_ShouldReturnSuccess() {
        // Given
        String jsonBody = """
            {
                "to": "test@example.com",
                "subject": "Test Subject",
                "message": "Test Message"
            }
            """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);

        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/test/send-mail",
                entity,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("Email sent successfully");

        verify(emailService, times(1)).sendEmail(
                eq("test@example.com"),
                eq("Test Subject"),
                eq("Test Message")
        );
    }

    @Test
    void testUserCreated_WithParameters_ShouldReturnSuccess() {
        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/test/user-created?email={email}&username={username}&userId={userId}",
                null,
                String.class,
                "test@example.com", "testuser", 1L
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("User created event sent for: testuser (ID: 1)");

        verify(userEventProducer, times(1)).sendUserCreated(
                eq("test@example.com"),
                eq("testuser"),
                eq(1L)
        );
    }

    @Test
    void testUserDeleted_WithParameters_ShouldReturnSuccess() {
        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/test/user-deleted?email={email}&username={username}&userId={userId}",
                null,
                String.class,
                "delete@example.com", "deleteuser", 2L
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("User deleted event sent for: deleteuser (ID: 2)");

        verify(userEventProducer, times(1)).sendUserDeleted(
                eq("delete@example.com"),
                eq("deleteuser"),
                eq(2L)
        );
    }

    @Test
    void testUserUpdated_WithParameters_ShouldReturnSuccess() {
        // When
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/test/user-updated?email={email}&username={username}&userId={userId}",
                null,
                String.class,
                "update@example.com", "updateuser", 3L
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("User updated event sent for: updateuser (ID: 3)");

        verify(userEventProducer, times(1)).sendUserUpdated(
                eq("update@example.com"),
                eq("updateuser"),
                eq(3L)
        );
    }

    @Test
    void health_ShouldReturnServiceStatus() {
        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/test/health",
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("User Service is running!");
    }

//    @Test
//    void sendEmail_WithInvalidJson_ShouldReturnBadRequest() {
//        // Given - невалидный JSON
//        String invalidJson = """
//            {
//                "to": "invalid-email",
//                "subject": "",
//                "message": ""
//            }
//            """;
//
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_JSON);
//        HttpEntity<String> entity = new HttpEntity<>(invalidJson, headers);
//
//        // When
//        ResponseEntity<String> response = restTemplate.postForEntity(
//                "/api/test/send-mail",
//                entity,
//                String.class
//        );
//
//        // Then
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
//
//        // Email service не должен быть вызван при невалидных данных
//        verify(emailService, never()).sendEmail(anyString(), anyString(), anyString());
//    }

    @Test
    void testUserCreated_WithMissingParameters_ShouldReturnBadRequest() {
        // When - отсутствует обязательный параметр
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/test/user-created?email={email}&username={username}",
                null,
                String.class,
                "test@example.com", "testuser"
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        // Event producer не должен быть вызван при отсутствующих параметрах
        verify(userEventProducer, never()).sendUserCreated(anyString(), anyString(), anyLong());
    }
}