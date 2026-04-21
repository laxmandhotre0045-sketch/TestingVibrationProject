package com.test.controller.vibrationanalysis;



import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.test.service.vibrationanalysis.ParameterService;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/parameters")
@Tag(name = "Parameter APIs", description = "Vibration parameters and statistics")
public class ParameterController {

    private final ParameterService parameterService;

    public ParameterController(ParameterService parameterService) {
        this.parameterService = parameterService;
    }

    /**
     * GET /api/v1/parameters/summary
     * Get parameter summary for a machine
     */
    @GetMapping("/summary")
    public ResponseEntity<?> getParameterSummary(
            @RequestParam String machineId,
            @RequestParam String channel,
            @RequestParam(defaultValue = "2000") long timeWindowMs) {

        try {
            Map<String, Object> result = parameterService.getParameterSummary(machineId, channel, timeWindowMs);
            Object status = result.get("status");
            if (status instanceof Integer code && code == 404) {
                return ResponseEntity.status(404).body(Map.of("error", result.get("error")));
            }
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/v1/parameters/trends
     * Get parameter trends over time
     */
    @GetMapping("/trends")
    public ResponseEntity<?> getParameterTrends(
            @RequestParam String machineId,
            @RequestParam(required = false) String channel,
            @RequestParam(defaultValue = "60000") long timeRangeMs) {

        try {
            Map<String, Object> result = parameterService.getParameterTrends(machineId, channel, timeRangeMs);
            Object status = result.get("status");
            if (status instanceof Integer code && code == 404) {
                return ResponseEntity.status(404).body(Map.of("error", result.get("error")));
            }
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
