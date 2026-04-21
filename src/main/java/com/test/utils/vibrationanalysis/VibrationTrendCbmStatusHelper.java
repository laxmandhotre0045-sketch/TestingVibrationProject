package com.test.utils.vibrationanalysis;

import java.util.List;

import com.test.entity.vibrationanalysis.VibrationChannelThreshold;
import com.test.entity.vibrationanalysis.VibrationTrendPoint;

/**
 * Rolls up per-metric threshold bands into mutually exclusive NORMAL / WARNING / CRITICAL flags
 * (caution band → warning flag; threshold warning band → critical flag).
 */
public final class VibrationTrendCbmStatusHelper {

    private VibrationTrendCbmStatusHelper() {}

    /**
     * Worst band across all thresholds for this channel; OK if list empty.
     */
    public static VibrationThresholdEvaluator.Band worstBandForChannel(
            VibrationTrendPoint metricsProbe,
            List<VibrationChannelThreshold> thresholdsForChannel) {
        VibrationThresholdEvaluator.Band worst = VibrationThresholdEvaluator.Band.OK;
        if (thresholdsForChannel == null || thresholdsForChannel.isEmpty()) {
            return worst;
        }
        for (VibrationChannelThreshold t : thresholdsForChannel) {
            Double v = VibrationThresholdEvaluator.metricValue(metricsProbe, t.getMetric());
            VibrationThresholdEvaluator.Band b = VibrationThresholdEvaluator.evaluateUpperBound(v, t);
            if (b.ordinal() > worst.ordinal()) {
                worst = b;
            }
        }
        return worst;
    }

    public static void applyStatusFlags(VibrationTrendPoint.VibrationTrendPointBuilder builder,
                                        VibrationThresholdEvaluator.Band worst) {
        builder.statusNormal(worst == VibrationThresholdEvaluator.Band.OK)
                .statusWarning(worst == VibrationThresholdEvaluator.Band.CAUTION)
                .statusCritical(worst == VibrationThresholdEvaluator.Band.WARNING);
    }
}
