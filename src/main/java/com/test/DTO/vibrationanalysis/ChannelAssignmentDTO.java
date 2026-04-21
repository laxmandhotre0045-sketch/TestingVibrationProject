package com.test.DTO.vibrationanalysis;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One DAQ channel slot (1-based) and what signal it carries.
 * Optional {@code machineAxis} maps this column to the machine frame (triax install).
 * Optional {@code transducerType} distinguishes MEMS vs ICP piezo etc.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChannelAssignmentDTO {
    private Integer channelIndex;
    private String signalType;
    /** e.g. AXIAL, VERTICAL, HORIZONTAL — optional */
    private String machineAxis;
    /** e.g. MEMS, ICP_PIEZO — optional */
    private String transducerType;
}
