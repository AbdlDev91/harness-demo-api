package com.harnessdemo;

import java.time.Clock;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LabController {

    private static final Logger log = LoggerFactory.getLogger(LabController.class);

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Clock clock;

    public LabController(Clock clock) {
        this.clock = clock;
    }

    @GetMapping("/hello")
    public String hello() {
        log.info("GET /hello");
        return "Hello";
    }

    @GetMapping("/time")
    public TimeResponse time() {
        ZonedDateTime now = ZonedDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        log.info("GET /time -> {}", now);
        return new TimeResponse(
                now.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                now.format(DateTimeFormatter.ISO_LOCAL_DATE),
                now.format(TIME_FORMAT),
                now.getZone().getId());
    }

    @GetMapping("/health")
    public String health() {
        // Debug level: Kubernetes calls this endpoint every 5 seconds
        log.debug("GET /health");
        return "I'm healthy";
    }
}