package com.test.DTO.vibrationanalysis;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VibrationDataCollectionRequestDTO {
    private String sensorId;  // macSensorId
    private String lor;
    private String fmax;
    private String ksps;
    private String miniutes;
    private Integer totalChannelCount;
    private List<ChannelAssignmentDTO> channels;
}
