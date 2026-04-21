package com.test.DTO.vibrationanalysis;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for time waveform data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WaveformResponseDTO {
    private String sensorId;
    private Integer channelIndex;
    private String channelName;
    private long timestamp;
    private String apiStatus;
    private WaveformDataDTO waveformData;
    private ChannelStatsDTO channelStats;
    private String alarmLevel;
    private String staleSignal;
    private String deviceStatus;
    private String faultIndicator;
    private boolean dataIsLive;
    private String viewMode;
    private String message;
}