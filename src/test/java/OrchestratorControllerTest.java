import com.example.service1.client.Service2Client;
import com.example.service1.client.Service3Client;
import com.example.service1.controller.OrchestratorController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class OrchestratorControllerTest {

    @Mock
    private Service2Client service2Client;

    @Mock
    private Service3Client service3Client;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private OrchestratorController orchestratorController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testHealth() {
        String response = orchestratorController.health(request);
        assertThat(response).isEqualTo("Up");
    }

    @Test
    void testOrchestrateSuccess() {
        // Input payload
        Map<String, Object> payload = new HashMap<>();
        payload.put("name", "John");

        when(service2Client.greet(anyString())).thenReturn("Hello from S2");
        when(service3Client.name(anyString(), eq(payload))).thenReturn("John from S3");

        ResponseEntity<?> response = orchestratorController.orchestrate(payload);

        assertThat(response).isNotNull();
        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        Map<String, String> body = (Map<String, String>) response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.get("message")).isEqualTo("Hello from S2 John from S3");

        verify(service2Client, times(1)).greet(anyString());
        verify(service3Client, times(1)).name(anyString(), eq(payload));
    }

    @Test
    void testOrchestrateService3ThrowsException() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("key", "value");

        when(service2Client.greet(anyString())).thenReturn("Hello from S2");
        when(service3Client.name(anyString(), anyMap())).thenThrow(new RuntimeException("Service3 failed"));

        ResponseEntity<?> response = orchestratorController.handleErrors(new RuntimeException("Service3 failed"));

        assertThat(response.getStatusCodeValue()).isEqualTo(400);
        assertThat(response.getBody())
                .isEqualTo(Collections.singletonMap("error", "Service3 failed"));
    }

    @Test
    void testOrchestrateService2ThrowsException() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("name", "John");

        when(service2Client.greet(anyString())).thenThrow(new RuntimeException("Service2 error"));

        try {
            orchestratorController.orchestrate(payload);
        } catch (RuntimeException ex) {
            assertThat(ex.getMessage()).isEqualTo("Service2 error");
        }

        verify(service2Client, times(1)).greet(anyString());
        verify(service3Client, never()).name(anyString(), anyMap());
    }

    @Test
    void testHandleErrors() {
        Exception ex = new Exception("Something went wrong");
        ResponseEntity<?> response = orchestratorController.handleErrors(ex);

        assertThat(response).isNotNull();
        assertThat(response.getStatusCodeValue()).isEqualTo(400);
        Map<String, String> body = (Map<String, String>) response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.get("error")).isEqualTo("Something went wrong");
    }

    @Test
    void testGreet() {
        // Mock the Feign client call service2
        when(service2Client.greet(anyString())).thenReturn("Hello from S2");
        String response = service2Client.greet("123-trace-id");
        assertThat(response).isEqualTo("Hello from S2");
        Mockito.verify(service2Client).greet("123-trace-id");
    }

    @Test
    void testName() {
        // Mock the Feign client call service3
        // Prepare payload
        Map<String, Object> payload = new HashMap<>();
        payload.put("name", "John");

        when(service3Client.name(anyString(), anyMap())).thenReturn("John from S3");
        String response = service3Client.name("trace-123", payload);
        assertThat(response).isEqualTo("John from S3");
        Mockito.verify(service3Client).name("trace-123", payload);
    }
}