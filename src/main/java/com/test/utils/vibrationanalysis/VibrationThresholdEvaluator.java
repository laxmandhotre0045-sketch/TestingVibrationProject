package com.test.utils.vibrationanalysis;

import com.test.entity.vibrationanalysis.VibrationChannelThreshold;
import com.test.entity.vibrationanalysis.VibrationThresholdMetric;
import com.test.entity.vibrationanalysis.VibrationTrendPoint;

/**
 * Maps trend metrics to dashboard bands (OK / caution / warning) using upper limits.
 */
public final class VibrationThresholdEvaluator {

    public enum Band {
        OK,
        CAUTION,
        WARNING
    }

    private VibrationThresholdEvaluator() {}

    public static Double metricValue(VibrationTrendPoint p, VibrationThresholdMetric metric) {
        if (p == null || metric == null) {
            return null;
        }
        return switch (metric) {
            case RMS_G -> p.getRmsG();
            case VRMS_MM_S -> p.getVrmsMmS();
            case TRANSIENTS_PEAK_G -> p.getTransientsPeakG();
            case SATURATION_RATIO -> p.getSaturationRatio();
            case CREST_FACTOR -> p.getCrestFactor();
            case SKEWNESS -> p.getSkewness();
            case TEMPERATURE_C -> null;
        };
    }

    /**
     * Upper-bound rule: WARNING if value &gt;= warningMax; else CAUTION if value &gt;= cautionMax; else OK.
     * Disabled thresholds or null value → OK.
     */
    public static Band evaluateUpperBound(Double value, VibrationChannelThreshold t) {
        if (t == null || Boolean.FALSE.equals(t.getEnabled())) {
            return Band.OK;
        }
        if (value == null || value.isNaN()) {
            return Band.OK;
        }
        if (t.getWarningMax() != null && value >= t.getWarningMax()) {
            return Band.WARNING;
        }
        if (t.getCautionMax() != null && value >= t.getCautionMax()) {
            return Band.CAUTION;
        }
        return Band.OK;
    }
}
