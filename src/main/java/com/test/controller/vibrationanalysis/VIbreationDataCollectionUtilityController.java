package com.test.controller.vibrationanalysis;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.test.DTO.vibrationanalysis.VibrationDataCollectionRequestDTO;
import com.test.config.ApiVersionConfig;
import com.test.service.vibrationanalysis.VIbreationDataCollectionUtilityService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(ApiVersionConfig.API_VERSION + "/vibreationDataAqUtility")
public class VIbreationDataCollectionUtilityController {

    @Autowired
    private  VIbreationDataCollectionUtilityService vibrationDataCollectionUtilityService;

    @Value("${vibration.analysis.upload.api.key:}")
    private String apiKey;


    @PostMapping("/createOrUpdate")
    public ResponseEntity<?> saveUtilityForSensor(
            @RequestBody VibrationDataCollectionRequestDTO request) {
        return vibrationDataCollectionUtilityService.saveUtilityForSensor(request);
    }

    @GetMapping("/sensor/{sensorId}")
    public ResponseEntity<?> getUtilityForSensor(
            HttpServletRequest request,
            @PathVariable String sensorId) {
        System.out.println(sensorId);

        return vibrationDataCollectionUtilityService.getUtilityForSensor(sensorId);
    }

}
