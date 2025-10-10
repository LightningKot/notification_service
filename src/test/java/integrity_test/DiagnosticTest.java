package integrity_test;

import com.example.Main;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(
        classes = Main.class, // Указываем главный класс
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
public class DiagnosticTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void fullDiagnostic() {
        System.out.println("=== STARTING DIAGNOSTIC ===");

        // 1. Проверяем базовую доступность
        testGetEndpoint("/api/test/health");
        testGetEndpoint("/api/test/send-mail");
        testGetEndpoint("/api/test/user-created");
        // 2. Проверяем отправку email с параметрами
        testPostWithParams();
        // 3. Проверяем отправку email с JSON
        //testPostWithJson();
        System.out.println("=== DIAGNOSTIC COMPLETE ===");
    }

    private void testGetEndpoint(String url) {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            System.out.println("✅ GET " + url + " -> " + response.getStatusCode());
            if (response.getBody() != null) {
                System.out.println("   Body: " + response.getBody().substring(0, Math.min(100, response.getBody().length())));
            }
        } catch (Exception e) {
            System.out.println("❌ GET " + url + " -> ERROR: " + e.getMessage());
        }
    }

    private void testPostWithParams() {
        try {
            String url = "/api/test/send-mail?to=test@example.com&subject=Test&message=Hello";
            ResponseEntity<String> response = restTemplate.postForEntity(url, null, String.class);
            System.out.println("✅ POST " + url + " -> " + response.getStatusCode());
            System.out.println("   Body: " + response.getBody());
        } catch (Exception e) {
            System.out.println("❌ POST with params -> ERROR: " + e.getMessage());
        }
    }

//    private void testPostWithJson() {
//        try {
//            String json = "{\"to\":\"test@example.com\",\"subject\":\"Test\",\"message\":\"Hello\"}";
//
//            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
//            headers.set("Content-Type", "application/json");
//            org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(json, headers);
//
//            ResponseEntity<String> response = restTemplate.postForEntity("/api/v1/email/send", entity, String.class);
//            System.out.println("✅ POST /api/v1/email/send -> " + response.getStatusCode());
//            System.out.println("   Body: " + response.getBody());
//        } catch (Exception e) {
//            System.out.println("❌ POST with JSON -> ERROR: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
}