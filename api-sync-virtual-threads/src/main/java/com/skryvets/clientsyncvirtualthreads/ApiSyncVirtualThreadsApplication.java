package com.skryvets.clientsyncvirtualthreads;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@SpringBootApplication
public class ApiSyncVirtualThreadsApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiSyncVirtualThreadsApplication.class, args);
    }

}

@RestController
@Slf4j
@RequiredArgsConstructor
class AppController {

    private final RestClient restClient;

    @GetMapping("/")
    ResponseEntity<Map<String, String>> root(HttpServletRequest request) throws InterruptedException {
        var count = 10;
        Instant start = Instant.now();
        for (int i = 0; i < count; i++) {
            var response = makeCall();
            log.info("Response: {}", response);
        }
        Instant end = Instant.now();
        log.info("Total Time: {} ms", Duration.between(start, end).toMillis());

        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    String makeCall() {
        return restClient
            .get()
            .uri("/")
            .retrieve()
            .body(String.class);
    }

}

@Configuration
class BeanConfig {

    @Bean
    RestClient restClient() {
        return RestClient.create("http://localhost:7978");
    }

}
