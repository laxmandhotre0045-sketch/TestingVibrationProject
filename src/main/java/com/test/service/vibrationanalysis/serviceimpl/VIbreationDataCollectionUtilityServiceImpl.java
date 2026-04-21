package com.test.service.vibrationanalysis.serviceimpl;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.test.DTO.vibrationanalysis.VibrationDataCollectionRequestDTO;
import com.test.service.vibrationanalysis.VIbreationDataCollectionUtilityService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class VIbreationDataCollectionUtilityServiceImpl implements VIbreationDataCollectionUtilityService {

    @Override
    public ResponseEntity<?> saveUtilityForSensor(VibrationDataCollectionRequestDTO request) {
        log.info("Saving utility for sensor: {}", request != null ? request.getSensorId() : "unknown");
        if (request == null) {
            return ResponseEntity.badRequest().body("Request cannot be null");
        }
        return ResponseEntity.ok("Utility saved successfully");
    }

    @Override
    public ResponseEntity<?> getUtilityForSensor(String sensorId) {
        log.info("Getting utility for sensor: {}", sensorId);
        if (sensorId == null || sensorId.isBlank()) {
            return ResponseEntity.badRequest().body("Sensor ID cannot be null or blank");
        }
        return ResponseEntity.ok("Utility retrieved");
    }
}
