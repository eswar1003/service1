package com.example.service1;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class Service1ApplicationTest {

    @Test
    void contextLoads() {
        // This test will pass if the Spring application context starts successfully
    }

    @Test
    void mainExecutesWithoutException() {
        // Calling main() just to cover the line
        // Do NOT rely on actual Feign/Eureka beans here
        Service1Application.main(new String[]{});
    }
}