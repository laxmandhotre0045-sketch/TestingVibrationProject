package com.test.controller.vibrationanalysis;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.test.DTO.vibrationanalysis.ApiResponse;
import com.test.DTO.vibrationanalysis.WaveformResponseDTO;
import com.test.DTO.vibrationanalysis.SpectrumResponseDTO;
import com.test.service.vibrationanalysis.VibrationAnalysisService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/graphs")
@Tag(name = "Graph APIs", description = "Vibration analysis graphs and visualizations")
public class GraphController {

    private final VibrationAnalysisService analysisService;

    public GraphController(VibrationAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    /**
     * GET /api/v1/graphs/time-waveform
     * Get time waveform data
     */
    @GetMapping("/time-waveform")
    @Operation(summary = "Get time waveform data")
    public ResponseEntity<ApiResponse<WaveformResponseDTO>> getTimeWaveform(
            @Parameter(description = "Sensor ID") @RequestParam Long sensorId,
            @Parameter(description = "Channel index (1-based)") @RequestParam Integer channelIndex,
            @Parameter(description = "Time window in milliseconds") @RequestParam(defaultValue = "2000") long timeWindowMs,
            @Parameter(description = "Page number (zero-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "2048") int size) {

        log.info("Request for time-waveform: sensorId={}, channelIndex={}, page={}, size={}", sensorId, channelIndex, page, size);

        try {
            WaveformResponseDTO response = analysisService.generateWaveformResponse(sensorId, channelIndex, timeWindowMs, page, size);
            if ("ERROR".equals(response.getApiStatus())) {
                return ResponseEntity.status(404).body(ApiResponse.failure("NO_DATA", "No vibration data found"));
            }
            return ResponseEntity.ok(ApiResponse.success("Waveform data retrieved", response));
        } catch (Exception e) {
            log.error("Error in getTimeWaveform: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(ApiResponse.failure("ERROR", "Internal server error"));
        }
    }

    /**
     * GET /api/v1/graphs/fft-spectrum
     * Get FFT spectrum data
     */
    @GetMapping("/fft-spectrum")
    @Operation(summary = "Get FFT spectrum data")
    public ResponseEntity<ApiResponse<SpectrumResponseDTO>> getFftSpectrum(
            @Parameter(description = "Sensor ID") @RequestParam Long sensorId,
            @Parameter(description = "Channel index (1-based)") @RequestParam Integer channelIndex,
            @Parameter(description = "Time window in milliseconds") @RequestParam(defaultValue = "2000") long timeWindowMs,
            @Parameter(description = "Page number (zero-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "2048") int size) {

        log.info("Request for fft-spectrum: sensorId={}, channelIndex={}, page={}, size={}", sensorId, channelIndex, page, size);

        try {
            SpectrumResponseDTO response = analysisService.generateSpectrumResponse(sensorId, channelIndex, timeWindowMs, page, size);
            if ("ERROR".equals(response.getApiStatus())) {
                return ResponseEntity.status(404).body(ApiResponse.failure("NO_DATA", "No vibration data found"));
            }
            return ResponseEntity.ok(ApiResponse.success("Spectrum data retrieved", response));
        } catch (Exception e) {
            log.error("Error in getFftSpectrum: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(ApiResponse.failure("ERROR", "Internal server error"));
        }
    }
}