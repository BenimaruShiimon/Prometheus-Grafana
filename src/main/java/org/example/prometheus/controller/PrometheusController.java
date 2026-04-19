package org.example.prometheus.controller;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PrometheusController {
    private final Counter requestAnswer;
    private final Counter counterFor404err;
    private final Counter counrerFor500err;

    @Value("${app.memory-critical-consumer.size-mb:1000}")
    private int sizeOfMemory;

    public PrometheusController(MeterRegistry registry) {
        this.requestAnswer = registry.counter("app.http_requests_total");
        this.counterFor404err = registry.counter("app.http_errors_404_total");
        this.counrerFor500err = registry.counter("app.http_errors_500_total");
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        requestAnswer.increment();
        return ResponseEntity.ok().build();
    }

    @GetMapping("not-found")
    public ResponseEntity<String> notFound() {
        counterFor404err.increment();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Не найдено");
    }

    @GetMapping("/err")
    public ResponseEntity<String> errorOnServer(@RequestParam(defaultValue = "false") boolean throwErr) {
        if (throwErr) {
            counrerFor500err.increment();
            throw new RuntimeException("Ошибка внутри сервера!");
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/memory-crit")
    public ResponseEntity<String> criticalMemory() {
        requestAnswer.increment();
        byte[] memoryHog = new byte[sizeOfMemory * 1024 * 1024];
        return ResponseEntity.ok("Потребление памяти " + sizeOfMemory + "MB RAM");
    }

    @GetMapping("/count-request")
    public ResponseEntity<String> getReqCount() {
        return ResponseEntity.ok("Общее количество запросов: " + (long) requestAnswer.count());
    }
}
