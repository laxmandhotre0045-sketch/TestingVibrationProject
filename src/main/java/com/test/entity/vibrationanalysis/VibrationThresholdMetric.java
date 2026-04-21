package com.test.entity.vibrationanalysis;

/**
 * Metric key for per-channel CBM thresholds. Aligns with {@link VibrationTrendPoint} fields
 * (and future temperature when available on trend rows).
 */
public enum VibrationThresholdMetric {
    RMS_G,
    VRMS_MM_S,
    TRANSIENTS_PEAK_G,
    SATURATION_RATIO,
    CREST_FACTOR,
    SKEWNESS,
    /** Placeholder until temperature is stored on trend points */
    TEMPERATURE_C
}
