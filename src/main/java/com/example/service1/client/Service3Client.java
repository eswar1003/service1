package com.example.service1.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;

//@FeignClient(name = "service3", url = "${service3.url}")
@FeignClient(name = "service3")
public interface Service3Client {
    @PostMapping("/api/name")
    String name(@RequestHeader("X-Trace-Id") String traceId, @RequestBody Map<String, Object> payload);
}
