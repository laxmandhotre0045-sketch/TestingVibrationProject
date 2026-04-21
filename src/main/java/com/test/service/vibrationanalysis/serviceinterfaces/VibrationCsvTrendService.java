package com.test.service.vibrationanalysis.serviceinterfaces;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

public interface VibrationCsvTrendService {
    ResponseEntity<?> uploadCsvAndSaveTrends(String sensorId, int channelCount, MultipartFile file);
}
