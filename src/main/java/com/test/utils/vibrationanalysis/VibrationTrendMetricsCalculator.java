package com.test.utils.vibrationanalysis;

import java.util.Arrays;

/**
 * Computes trend metrics from acceleration time series in <b>g</b>.
 */
public final class VibrationTrendMetricsCalculator {

    private static final double G_TO_MS2 = 9.80665;

    private VibrationTrendMetricsCalculator() {}

    public record TrendMetrics(
            double rmsG,
            double vrmsMmS,
            double transientsPeakG,
            double saturationRatio,
            double crestFactor,
            double skewness,
            Double estimatedSampleRateHz
    ) {}

    /**
     * @param accelerationG samples in g
     * @param sampleRateHz    used for velocity integration; if null or &lt;= 0, VRMS is set to NaN and rate null
     */
    public static TrendMetrics compute(double[] accelerationG, Double sampleRateHz) {
        if (accelerationG == null || accelerationG.length == 0) {
            return new TrendMetrics(Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN, null);
        }

        double mean = mean(accelerationG);
        double rms = rms(accelerationG);
        double peak = peakAbs(accelerationG);
        double skew = skewness(accelerationG, mean, stdDev(accelerationG, mean));
        double sat = saturationRatio(accelerationG);
        double cf = rms > 1e-12 ? peak / rms : Double.NaN;

        double vrmsMmS = Double.NaN;
        Double fs = (sampleRateHz != null && sampleRateHz > 0) ? sampleRateHz : null;
        if (fs != null) {
            double dt = 1.0 / fs;
            double[] aMs2 = new double[accelerationG.length];
            for (int i = 0; i < accelerationG.length; i++) {
                aMs2[i] = accelerationG[i] * G_TO_MS2;
            }
            double[] velocityMs = integrate(aMs2, dt);
            double vMean = mean(velocityMs);
            for (int i = 0; i < velocityMs.length; i++) {
                velocityMs[i] -= vMean;
            }
            vrmsMmS = rms(velocityMs) * 1000.0;
        }

        return new TrendMetrics(rms, vrmsMmS, peak, sat, cf, skew, fs);
    }

    /** Estimate sample rate from uniformly spaced time column (seconds). */
    public static Double estimateSampleRateFromTime(double[] timeSeconds) {
        if (timeSeconds == null || timeSeconds.length < 2) {
            return null;
        }
        int n = Math.min(timeSeconds.length - 1, 10000);
        double sumDt = 0;
        int count = 0;
        for (int i = 0; i < n; i++) {
            double dt = timeSeconds[i + 1] - timeSeconds[i];
            if (dt > 0 && dt < 3600) {
                sumDt += dt;
                count++;
            }
        }
        if (count == 0) {
            return null;
        }
        double medianDt = sumDt / count;
        return medianDt > 0 ? 1.0 / medianDt : null;
    }

    private static double[] integrate(double[] a, double dt) {
        double[] v = new double[a.length];
        v[0] = 0;
        for (int i = 1; i < a.length; i++) {
            v[i] = v[i - 1] + 0.5 * (a[i] + a[i - 1]) * dt;
        }
        return v;
    }

    private static double mean(double[] x) {
        double s = 0;
        for (double v : x) {
            s += v;
        }
        return s / x.length;
    }

    private static double rms(double[] x) {
        double s = 0;
        for (double v : x) {
            s += v * v;
        }
        return Math.sqrt(s / x.length);
    }

    private static double peakAbs(double[] x) {
        double m = 0;
        for (double v : x) {
            double a = Math.abs(v);
            if (a > m) {
                m = a;
            }
        }
        return m;
    }

    private static double stdDev(double[] x, double mean) {
        double s = 0;
        for (double v : x) {
            double d = v - mean;
            s += d * d;
        }
        return Math.sqrt(s / x.length);
    }

    private static double skewness(double[] x, double mean, double sigma) {
        if (sigma < 1e-15 || x.length < 3) {
            return Double.NaN;
        }
        double m3 = 0;
        for (double v : x) {
            double z = (v - mean) / sigma;
            m3 += z * z * z;
        }
        return m3 / x.length;
    }

    private static double saturationRatio(double[] x) {
        if (x.length == 0) {
            return Double.NaN;
        }
        double min = Arrays.stream(x).min().orElse(0);
        double max = Arrays.stream(x).max().orElse(0);
        double span = max - min;
        if (span < 1e-12) {
            return 0;
        }
        final double eps = 1e-5 * span;
        int hits = 0;
        for (double v : x) {
            if (Math.abs(v - min) <= eps || Math.abs(v - max) <= eps) {
                hits++;
            }
        }
        return (double) hits / x.length;
    }
}
