package com.skryvets.apiasyncvirtualthreads;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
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
public class ApiAsyncVirtualThreadsApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiAsyncVirtualThreadsApplication.class, args);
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
        var futures = IntStream.range(0, count)
            .mapToObj(i ->
                CompletableFuture
                    .supplyAsync(this::makeCall)
                    .thenAccept(response -> log.info("Response: {}", response))
            )
            .toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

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

