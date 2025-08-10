package com.skryvets.appserver;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class DownstreamServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DownstreamServerApplication.class, args);
    }
}

@RestController
@Slf4j
class AppController {

    @GetMapping("/")
    ResponseEntity<Map<String, String>> root(HttpServletRequest request) throws InterruptedException {
        String qs = request.getQueryString();
        log.info("Accepting {} {}{} from {} UA='{}'",
            request.getMethod(),
            request.getRequestURI(),
            (qs == null ? "" : "?" + qs),
            request.getRemoteAddr(),
            request.getHeader("User-Agent"));
        Thread.sleep(1000);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

}
