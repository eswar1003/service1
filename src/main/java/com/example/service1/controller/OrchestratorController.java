package com.example.service1.controller;

import com.example.service1.client.Service2Client;
import com.example.service1.client.Service3Client;
import org.slf4j.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class OrchestratorController {
    private static final Logger logger = LoggerFactory.getLogger(OrchestratorController.class);

    private final Service2Client service2Client;
    private final Service3Client service3Client;

    public OrchestratorController(Service2Client service2Client, Service3Client service3Client) {
        this.service2Client = service2Client;
        this.service3Client = service3Client;
    }

    @GetMapping("/health")
    public String health(HttpServletRequest req) {
        String traceId = UUID.randomUUID().toString();
        MDC.put("traceId", traceId);
        logger.info("Service1: /health called, traceId={}", traceId);
        MDC.remove("traceId");
        return "Up";
    }

    @PostMapping("/orchestrate")
    public ResponseEntity<?> orchestrate(@RequestBody Map<String, Object> payload) {
        String traceId = UUID.randomUUID().toString();
        MDC.put("traceId", traceId);
        logger.info("Service1: Received /orchestrate call, traceId={}, payload={}", traceId, payload);

        // Call Service2 via Feign
        String s2resp = service2Client.greet(traceId);
        logger.info("Service1: Received from Service2 '{}', traceId={}", s2resp, traceId);

        // Call Service3 via Feign
        String s3resp = service3Client.name(traceId, payload);
        logger.info("Service1: Received from Service3 '{}', traceId={}", s3resp, traceId);

        String combined = s2resp + " " + s3resp;
        logger.info("Service1: Combined response '{}', traceId={}", combined, traceId);
        MDC.remove("traceId");

        return ResponseEntity.ok(java.util.Collections.singletonMap("message", combined));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleErrors(Exception ex) {
        String traceId = UUID.randomUUID().toString();
        MDC.put("traceId", traceId);
        logger.error("Service1: Error while orchestrating, traceId={}, error={}", traceId, ex.getMessage());
        MDC.remove("traceId");
        return ResponseEntity.badRequest()
                .body(java.util.Collections.singletonMap("error", ex.getMessage()));
    }
}
