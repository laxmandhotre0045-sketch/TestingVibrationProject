package com.test.entity.vibrationanalysis;

/**
 * Physical sensing technology for a channel (affects bandwidth, noise, and how thresholds are interpreted in the UI).
 * MEMS vs ICP piezo are both usually acceleration in g at the DAQ, but differ in typical frequency range and mounting sensitivity.
 */
public enum VibrationTransducerType {
    MEMS,
    ICP_PIEZO,
    VELOCITY_PROBE,
    OTHER
}
