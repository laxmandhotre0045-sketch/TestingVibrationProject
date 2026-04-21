package com.test.DTO.vibrationanalysis;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * SpectrumDataDTO - Frequency domain representation of vibration data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class SpectrumDataDTO {

    private String channelName;
    private double[] frequencies;
    private double[] amplitudes;
    private double[] x;
    private double[] y;
    private double frequencyResolution;
    private String unit;
    private long analysisTime;
    private String analysisType;
    private String message;
}
