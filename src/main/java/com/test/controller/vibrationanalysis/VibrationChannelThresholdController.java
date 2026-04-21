package com.test.controller.vibrationanalysis;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.test.DTO.vibrationanalysis.VibrationChannelThresholdItemDTO;
import com.test.config.ApiVersionConfig;
import com.test.service.vibrationanalysis.VibrationChannelThresholdService;

@RestController
@RequestMapping(ApiVersionConfig.API_VERSION + "/vibration-channel-thresholds")
public class VibrationChannelThresholdController {

    private final VibrationChannelThresholdService thresholdService;

    public VibrationChannelThresholdController(VibrationChannelThresholdService thresholdService) {
        this.thresholdService = thresholdService;
    }

    @GetMapping("/sensor/{sensorId}")
    public ResponseEntity<?> getForSensor(@PathVariable String sensorId) {
        return thresholdService.getThresholdsForSensor(sensorId);
    }

    @PutMapping("/sensor/{sensorId}")
    public ResponseEntity<?> replaceForSensor(
            @PathVariable String sensorId,
            @RequestBody List<VibrationChannelThresholdItemDTO> thresholds) {
        return thresholdService.replaceThresholdsForSensor(sensorId, thresholds);
    }
}
