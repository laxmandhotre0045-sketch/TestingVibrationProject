package com.test.DTO.vibrationanalysis;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ChannelStatsDTO - Contains statistical metrics for a single vibration channel
 * Used for chart annotations and metric display
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ChannelStatsDTO {
    
    private String channelName;      // CH0, CH1, ..., CH7
    private long dataCount;          // Total samples in the window
    private double minValue;         // Minimum amplitude
    private double maxValue;         // Maximum amplitude
    private double meanValue;        // Average/Mean amplitude
    private double rmsValue;         // Root Mean Square (important for vibration)
    private double stdDeviation;     // Standard deviation (variability)
    private double peakToPeak;       // Peak-to-Peak value
    private double kurtosis;         // Kurtosis (for anomaly detection)
    private double skewness;         // Skewness
    private long startTime;          // Start timestamp in milliseconds
    private long endTime;            // End timestamp in milliseconds
    private double samplingRate;     // Sampling rate in Hz
	
	
}

