package com.example.service1.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

//@FeignClient(name = "service2", url = "${service2.url}")
@FeignClient(name = "service2")
public interface Service2Client {
    @GetMapping("/api/greet")
    String greet(@RequestHeader("X-Trace-Id") String traceId);
}
