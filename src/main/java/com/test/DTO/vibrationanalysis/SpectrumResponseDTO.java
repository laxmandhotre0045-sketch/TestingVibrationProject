package com.test.DTO.vibrationanalysis;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for FFT spectrum data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpectrumResponseDTO {
    private String sensorId;
    private Integer channelIndex;
    private String channelName;
    private long timestamp;
    private String apiStatus;
    private SpectrumDataDTO spectrumData;
    private ChannelStatsDTO channelStats;
    private String alarmLevel;
    private String staleSignal;
    private String deviceStatus;
    private String faultIndicator;
    private boolean dataIsLive;
    private String viewMode;
    private String message;
}