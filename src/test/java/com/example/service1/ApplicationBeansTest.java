package com.example.service1;

import com.example.service1.client.Service2Client;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ApplicationBeansTest {

    @Autowired(required = false)
    private Service2Client service2Client;

    @Test
    void testFeignBeanLoaded() {
        assertThat(service2Client).isNotNull();
    }
}
