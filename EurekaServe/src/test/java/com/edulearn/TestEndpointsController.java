package com.edulearn;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class TestEndpointsController {

    @GetMapping("/actuator/health")
    String health() {
        return "health-ok";
    }

    @GetMapping("/actuator/info")
    String info() {
        return "info-ok";
    }

    @GetMapping("/secured")
    String secured() {
        return "secured-ok";
    }
}
