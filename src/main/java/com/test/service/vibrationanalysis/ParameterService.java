package com.test.service.vibrationanalysis;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.test.entity.vibrationanalysis.VibrationChannelData;
import com.test.repository.vibrationanalysis.VibrationChannelDataRepository;
import com.test.repository.vibrationanalysis.VibrationRepository;
import com.test.utils.vibrationanalysis.FFTUtil;

@Service
public class ParameterService {

    private final VibrationRepository vibrationRepository;
    private final VibrationChannelDataRepository channelDataRepository;

    private static final double SAMPLING_RATE = 12800.0;
    private static final int DOMINANT_FREQ_FFT_SIZE = 2048;

    public ParameterService(VibrationRepository vibrationRepository,
            VibrationChannelDataRepository channelDataRepository) {
        this.vibrationRepository = vibrationRepository;
        this.channelDataRepository = channelDataRepository;
    }

    public Map<String, Object> getParameterSummary(String machineId, String channel, long timeWindowMs) {
        Long endTime = vibrationRepository.findMaxTimestampByMachineId(machineId);
        if (endTime == null) {
            return Map.of("status", 404, "error", "No data found for machineId: " + machineId);
        }

        long startTime = Math.max(0, endTime - timeWindowMs);
        Integer channelIndex = parseChannelName(channel);
        if (channelIndex == null) {
            return Map.of("status", 400, "error", "Invalid channel: " + channel);
        }

        List<VibrationChannelData> values = channelDataRepository.findByMachineIdAndChannelIndexAndTimestampRange(
                machineId, channelIndex, startTime, endTime);

        if (values.isEmpty()) {
            return Map.of("status", 404, "error", "No channel data in selected time window");
        }

        double[] amplitudes = values.stream()
                .mapToDouble(v -> Optional.ofNullable(v.getValue()).orElse(0.0))
                .toArray();

        double rms = calculateRms(amplitudes);
        double peak = calculatePeak(amplitudes);
        double peakToPeak = calculatePeakToPeak(amplitudes);
        double crestFactor = peak / (rms + 1e-12);
        double kurtosis = calculateKurtosis(amplitudes);
        double dominantFreq = calculateDominantFrequency(amplitudes);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("machineId", machineId);
        response.put("channel", channel.toUpperCase());
        response.put("rms", rms);
        response.put("peak", peak);
        response.put("peakToPeak", peakToPeak);
        response.put("crestFactor", crestFactor);
        response.put("kurtosis", kurtosis);
        response.put("dominantFrequency", dominantFreq);
        response.put("startTime", startTime);
        response.put("endTime", endTime);
        response.put("sampleCount", amplitudes.length);
        return response;
    }

    public Map<String, Object> getParameterTrends(String machineId, String channel, long timeRangeMs) {
        Long endTime = vibrationRepository.findMaxTimestampByMachineId(machineId);
        if (endTime == null) {
            return Map.of("status", 404, "error", "No data found for machineId: " + machineId);
        }

        long safeRange = timeRangeMs > 0 ? timeRangeMs : 60000;
        long startTime = Math.max(0, endTime - safeRange);
        int windowSize = 50;

        List<Integer> channelIndices = channelDataRepository.findDistinctChannelIndicesByMachineId(machineId);
        if (channelIndices.isEmpty()) {
            return Map.of("status", 404, "error", "No channel indices found for machineId: " + machineId);
        }

        return buildAllChannelTrends(machineId, channelIndices, startTime, endTime, windowSize);
    }

    private Map<String, Object> buildAllChannelTrends(String machineId,
                                                       List<Integer> channelIndices,
                                                       long startTime,
                                                       long endTime,
                                                       int windowSize) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("machineId", machineId);
        response.put("channel", "ALL");
        response.put("windowSize", windowSize);

        Map<String, Object> channelTrends = new LinkedHashMap<>();
        for (Integer channelIndex : channelIndices) {
            String channelName = "CH" + (channelIndex - 1);
            List<VibrationChannelData> channelData = channelDataRepository
                    .findByMachineIdAndChannelIndex(machineId, channelIndex);
            if (channelData.isEmpty()) {
                continue;
            }

            List<Long> timestamps = channelData.stream()
                    .map(entry -> entry.getVibrationData().getTimestampMs())
                    .collect(Collectors.toList());
            List<Double> rmsTrend = buildRmsTrend(channelData, windowSize);

            channelTrends.put(channelName, Map.of(
                    "timestamps", timestamps,
                    "rmsTrend", rmsTrend,
                    "points", rmsTrend.size()));
        }

        response.put("channels", channelTrends);
        return response;
    }

    private List<Double> buildRmsTrend(List<VibrationChannelData> channelData, int windowSize) {
        List<Double> rmsValues = new ArrayList<>();
        int size = channelData.size();
        for (int start = 0; start < size; start += windowSize) {
            int end = Math.min(start + windowSize, size);
            int n = end - start;
            if (n <= 0) {
                continue;
            }
            double sumSq = 0.0;
            for (int i = start; i < end; i++) {
                sumSq += Math.pow(Optional.ofNullable(channelData.get(i).getValue()).orElse(0.0), 2);
            }
            rmsValues.add(Math.sqrt(sumSq / n));
        }
        return rmsValues;
    }

    private Integer parseChannelName(String channel) {
        if (channel == null) {
            return null;
        }
        String normalized = channel.trim().toUpperCase();
        if (normalized.startsWith("CH")) {
            try {
                int channelNumber = Integer.parseInt(normalized.substring(2));
                return channelNumber + 1;
            } catch (NumberFormatException e) {
                return null;
            }
        }
        try {
            return Integer.parseInt(normalized);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // -------------------------
    // Statistics helpers (shared)
    // -------------------------
    private double calculateRms(double[] values) {
        double sumSq = 0;
        for (double v : values) {
            sumSq += v * v;
        }
        return Math.sqrt(sumSq / values.length);
    }

    private double calculatePeak(double[] values) {
        double max = 0;
        for (double v : values) {
            max = Math.max(max, Math.abs(v));
        }
        return max;
    }

    private double calculatePeakToPeak(double[] values) {
        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        for (double v : values) {
            min = Math.min(min, v);
            max = Math.max(max, v);
        }
        return max - min;
    }

    private double calculateDominantFrequency(double[] values) {
        if (values.length < 10) return 0.0;

        double[] signal = new double[DOMINANT_FREQ_FFT_SIZE];
        int n = Math.min(values.length, DOMINANT_FREQ_FFT_SIZE);
        System.arraycopy(values, values.length - n, signal, DOMINANT_FREQ_FFT_SIZE - n, n);

        double[] windowed = FFTUtil.applyHannWindow(signal);
        FFTUtil.Complex[] fft = FFTUtil.fft(windowed);
        double[] magnitudes = FFTUtil.getMagnitudeSpectrum(fft);

        int peakIndex = 0;
        double peakValue = 0;
        for (int i = 1; i < magnitudes.length; i++) {
            if (magnitudes[i] > peakValue) {
                peakValue = magnitudes[i];
                peakIndex = i;
            }
        }

        double freqResolution = SAMPLING_RATE / DOMINANT_FREQ_FFT_SIZE;
        return peakIndex * freqResolution;
    }

    private double calculateKurtosis(double[] values) {
        if (values.length < 2) return 0;
        double mean = 0;
        for (double v : values) mean += v;
        mean /= values.length;

        double m4 = 0, m2 = 0;
        for (double v : values) {
            double diff = v - mean;
            m4 += diff * diff * diff * diff;
            m2 += diff * diff;
        }
        m4 /= values.length;
        m2 /= values.length;
        double variance = m2;
        return m4 / (variance * variance + 1e-12);
    }
}
// parameters of the vibration 
//harmonics  // frequecncy hz cpm order 

