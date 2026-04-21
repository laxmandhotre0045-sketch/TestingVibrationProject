package com.test.DTO.vibrationanalysis;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ChartDataDTO - Complete view response combining time and frequency domain.
 * Supports both waveform and FFT spectrum output.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ChartDataDTO {
    
    // Metadata
    private String systemName;             // "Vibration Monitoring System"
    private String sensorId;               // Sensor identifier in the main platform
    private String machineId;              // Legacy machine identifier alias
    private Integer channelIndex;          // 1-based channel index
    private String channelName;            // Current channel label
    private long timestamp;                // When data was generated
    private String apiStatus;              // "OK" | "WARNING" | "ERROR"
    
    // Waveform View (Time Domain)
    private WaveformDataDTO waveformData;
    
    // Spectrum View (Frequency Domain)
    private SpectrumDataDTO spectrumData;
    
    // Channel Statistics
    private ChannelStatsDTO channelStats;
    
    // System Information
    private SystemConfigDTO systemConfig;
    
    // Additional Metadata
    private String lastUpdateTime;         // ISO format timestamp
    private boolean dataIsLive;            // Is this live streaming or historical
    private String viewMode;               // "UI_NATIVE" | "DOWNSAMPLED" | "AVERAGED"

    private String alarmLevel;
    private String staleSignal;
    private String deviceStatus;
    private String faultIndicator;
    // Optional message when status is not OK (e.g. no recent data)
    private String message;

}


