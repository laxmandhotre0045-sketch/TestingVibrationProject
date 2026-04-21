package com.test.service.vibrationanalysis;

import org.springframework.http.ResponseEntity;

import com.test.DTO.vibrationanalysis.VibrationDataCollectionRequestDTO;

public interface VIbreationDataCollectionUtilityService {

    ResponseEntity<?> saveUtilityForSensor(VibrationDataCollectionRequestDTO request);

    ResponseEntity<?> getUtilityForSensor(String sensorId);
}
