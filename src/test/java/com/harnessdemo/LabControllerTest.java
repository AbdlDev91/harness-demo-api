package com.harnessdemo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;

class LabControllerTest {

    private final Clock fixedClock =
            Clock.fixed(Instant.parse("2026-12-19T07:56:12Z"), ZoneId.of("Europe/Paris"));

    private final LabController controller = new LabController(fixedClock);

    @Test
    void helloSaysHello() {
        assertEquals("Hello", controller.hello());
    }

    @Test
    void healthSaysHealthy() {
        assertEquals("I'm healthy", controller.health());
    }

    @Test
    void timeReturnsDateAndTime() {
        TimeResponse response = controller.time();
        assertEquals("2026-12-19T08:56:12+01:00", response.datetime());
        assertEquals("2026-12-19", response.date());
        assertEquals("08:56:12", response.time());
        assertEquals("Europe/Paris", response.timezone());
    }
}
