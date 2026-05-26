package com.jincrates.pforder.temporal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SampleHealthController {

    @GetMapping("/api/health")
    HealthResponse health() {
        return new HealthResponse("UP", "pf-order-temporal");
    }

    record HealthResponse(String status, String service) {
    }
}
