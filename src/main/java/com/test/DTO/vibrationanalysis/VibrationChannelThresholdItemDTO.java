package com.test.DTO.vibrationanalysis;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One threshold row for {@code PUT /vibration-channel-thresholds/sensor/{sensorId}}.
 * Omit {@code id} on create/replace batch.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VibrationChannelThresholdItemDTO {
    private Long id;
    private Integer channelIndex;
    private String metric;
    private Double cautionMax;
    private Double warningMax;
    private Boolean enabled;
}
