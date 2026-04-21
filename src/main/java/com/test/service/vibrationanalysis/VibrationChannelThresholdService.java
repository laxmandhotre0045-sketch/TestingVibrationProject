package com.test.service.vibrationanalysis;

import java.util.List;

import org.springframework.http.ResponseEntity;

import com.test.DTO.vibrationanalysis.VibrationChannelThresholdItemDTO;

public interface VibrationChannelThresholdService {

    ResponseEntity<?> getThresholdsForSensor(String sensorId);

    ResponseEntity<?> replaceThresholdsForSensor(String sensorId, List<VibrationChannelThresholdItemDTO> thresholds);
}
