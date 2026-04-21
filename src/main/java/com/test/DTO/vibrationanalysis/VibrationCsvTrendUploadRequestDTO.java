package com.test.DTO.vibrationanalysis;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VibrationCsvTrendUploadRequestDTO {
    private String sensorId;
    private int channelCount;
    private MultipartFile file;
}

