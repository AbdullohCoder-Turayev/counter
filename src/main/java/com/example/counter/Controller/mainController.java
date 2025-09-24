package com.example.counter.Controller;

import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.JsonNode;

import java.time.Instant;

@RestController
@RequestMapping("/api/camera")
public class mainController {
    @PostMapping("/heartbeat")
    public String receiveHeartbeat(@RequestBody JsonNode body) {
        // Extract SN safely
        String sn = (body.hasNonNull("sn") ? body.get("sn").asText() : "");
        long requestTime = (body.hasNonNull("time") ? body.get("time").asLong() : Instant.now().getEpochSecond());

        // If SN is missing/empty → return error
        if (sn == null || sn.trim().isEmpty()) {
            return """
            {
              "code": 1,
              "msg": "SN does not exist"
            }
            """;
        }

        // If request body is invalid → code 3
        if (!body.has("sn")) {
            return """
            {
              "code": 3,
              "msg": "Invalid request: missing SN field"
            }
            """;
        }

        // Otherwise return a real dynamic response
        long now = Instant.now().getEpochSecond();

        // Example: simulate report interval of last 5 minutes
        long dataStartTime = now - 300; // 5 minutes ago
        long dataEndTime = now;         // current time
        int timezone = 0;               // UTC (adjust if needed)
        int uploadInterval = 5;         // every 5 seconds

        return """
        {
          "code": 0,
          "msg": "success",
          "data": {
            "sn": "%s",
            "dataStartTime": %d,
            "dataEndTime": %d,
            "timezone": %d,
            "uploadInterval": %d,
            "time": %d
          }
        }
        """.formatted(sn, dataStartTime, dataEndTime, timezone, uploadInterval, requestTime);
    }
}
