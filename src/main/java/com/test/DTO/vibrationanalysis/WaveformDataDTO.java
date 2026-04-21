package com.test.DTO.vibrationanalysis;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * WaveformDataDTO - Time domain representation of vibration data
 * Contains sampled/compressed amplitude values for chart rendering
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class WaveformDataDTO {
    
    private String channelName;           // CH0, CH1, ..., CH7
    private long[] timestamps;            // Time in milliseconds (X-axis)
    private double[] amplitudes;          // Amplitude in mm/sec (Y-axis)
    private long duration;                // Total duration in milliseconds
    private int sampleCount;              // Number of samples returned (may be downsampled)
    private double samplingRate;          // Original sampling rate in Hz
    private int downsamplingFactor;       // Factor used for downsampling (1 = no downsampling)
    private String unit;                  // Unit of measurement (mm/sec for velocity)
    private long captureStartTime;        // When measurement started
    private String dataQuality;           // "native" | "downsampled" | "averaged"
    private double[] x;
    private double[] y;
	
}

