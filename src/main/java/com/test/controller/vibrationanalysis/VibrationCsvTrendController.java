package com.test.controller.vibrationanalysis;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.test.DTO.vibrationanalysis.VibrationCsvTrendUploadRequestDTO;
import com.test.config.ApiVersionConfig;
import com.test.service.vibrationanalysis.serviceinterfaces.VibrationCsvTrendService;

@RestController
@RequestMapping(ApiVersionConfig.API_VERSION + "/vibration-csv-trend")
public class VibrationCsvTrendController {

    private final VibrationCsvTrendService csvTrendService;

    public VibrationCsvTrendController(VibrationCsvTrendService csvTrendService) {
        this.csvTrendService = csvTrendService;
    }


    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> upload(
            @ModelAttribute VibrationCsvTrendUploadRequestDTO body) {
        return csvTrendService.uploadCsvAndSaveTrends(
                body.getSensorId(),
                body.getChannelCount(),
                body.getFile()
        );
    }
}
