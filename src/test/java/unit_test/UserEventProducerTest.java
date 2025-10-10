package unit_test;

import com.example.event.MyEvent;
import com.example.service.UserEventProducer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.util.concurrent.SettableListenableFuture;

import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserEventProducerTest {

    @Mock
    private KafkaTemplate<String, MyEvent> kafkaTemplate;

    @InjectMocks
    private UserEventProducer userEventProducer;

    @Captor
    private ArgumentCaptor<MyEvent> eventCaptor;

    private SettableListenableFuture<SendResult<String, MyEvent>> future;

    @BeforeEach
    void setUp() {
        future = new SettableListenableFuture<>();
    }

    @Test
    void sendUserEvent_ShouldSendToKafka() {
        // Given
        MyEvent event = new MyEvent();
        event.setEmail("test@example.com");
        event.setEventType("USER_CREATED");
        event.setUserId(1L);

        when(kafkaTemplate.send(eq("my_user-events"), any(MyEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(mock(SendResult.class)));

        // When
        userEventProducer.sendUserEvent(event);

        // Then
        verify(kafkaTemplate, times(1))
                .send(eq("my_user-events"), eventCaptor.capture());

        MyEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.getEmail()).isEqualTo("test@example.com");
        assertThat(capturedEvent.getEventType()).isEqualTo("USER_CREATED");
        assertThat(capturedEvent.getUserId()).isEqualTo(1L);
    }

    @Test
    void sendUserCreated_ShouldCreateAndSendEvent() {
        // Given
        when(kafkaTemplate.send(eq("my_user-events"), any(MyEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(mock(SendResult.class)));

        // When
        userEventProducer.sendUserCreated("test@example.com", "testuser", 1L);

        // Then
        verify(kafkaTemplate, times(1))
                .send(eq("my_user-events"), eventCaptor.capture());

        MyEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.getUserId()).isEqualTo(1L);
        assertThat(capturedEvent.getUsername()).isEqualTo("testuser");
        assertThat(capturedEvent.getEmail()).isEqualTo("test@example.com");
        assertThat(capturedEvent.getEventType()).isEqualTo("USER_CREATED");
        assertThat(capturedEvent.getTimestamp()).isNotNull();
    }

    @Test
    void sendUserDeleted_ShouldCreateAndSendEvent() {
        // Given
        when(kafkaTemplate.send(eq("my_user-events"), any(MyEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(mock(SendResult.class)));

        // When
        userEventProducer.sendUserDeleted("delete@example.com", "deleteuser", 2L);

        // Then
        verify(kafkaTemplate, times(1))
                .send(eq("my_user-events"), eventCaptor.capture());

        MyEvent capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.getUserId()).isEqualTo(2L);
        assertThat(capturedEvent.getUsername()).isEqualTo("deleteuser");
        assertThat(capturedEvent.getEmail()).isEqualTo("delete@example.com");
        assertThat(capturedEvent.getEventType()).isEqualTo("USER_DELETED");
        assertThat(capturedEvent.getTimestamp()).isNotNull();
    }

    @Test
    void sendUserEvent_ShouldHandleFailure() {
        // Given
        CompletableFuture<SendResult<String, MyEvent>> failedFuture =
                CompletableFuture.failedFuture(new RuntimeException("Kafka error"));

        when(kafkaTemplate.send(eq("my_user-events"), any(MyEvent.class)))
                .thenReturn(failedFuture);

        MyEvent event = new MyEvent();
        event.setEmail("test@example.com");
        event.setEventType("USER_CREATED");

        // When
        userEventProducer.sendUserEvent(event);

        // Then - should not throw exception, just log error
        verify(kafkaTemplate, times(1)).send(eq("my_user-events"), any(MyEvent.class));
    }
}