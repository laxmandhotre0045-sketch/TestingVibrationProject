package com.test.service.vibrationanalysis;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.test.DTO.vibrationanalysis.ChannelStatsDTO;
import com.test.DTO.vibrationanalysis.ChartDataDTO;
import com.test.DTO.vibrationanalysis.SpectrumDataDTO;
import com.test.DTO.vibrationanalysis.SpectrumResponseDTO;
import com.test.DTO.vibrationanalysis.SystemConfigDTO;
import com.test.DTO.vibrationanalysis.WaveformDataDTO;
import com.test.DTO.vibrationanalysis.WaveformResponseDTO;
import com.test.entity.vibrationanalysis.VibrationTrendPoint;
import com.test.repository.vibrationanalysis.VibrationChannelDataRepository;
import com.test.repository.vibrationanalysis.VibrationRepository;
import com.test.repository.vibrationanalysis.VibrationTrendPointRepository;
import com.test.utils.vibrationanalysis.FFTUtil;

@Service
public class VibrationAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(VibrationAnalysisService.class);

    private final VibrationTrendPointRepository trendPointRepository;
    private final VibrationChannelDataRepository vibrationChannelDataRepository;
    private final VibrationRepository vibrationRepository;

    private static final double SAMPLING_RATE = 12800.0;
    private static final int FFT_SIZE = 2048;
    private static final int DEFAULT_PAGE_SIZE = 2048;
    private static final int MAX_PAGE_SIZE = 8192;

    private static final Set<String> DEFAULT_CHANNELS =
            Set.of("CH0","CH1","CH2","CH3","CH4","CH5","CH6","CH7");

    public VibrationAnalysisService(VibrationTrendPointRepository trendPointRepository,
                                   VibrationChannelDataRepository vibrationChannelDataRepository,
                                   VibrationRepository vibrationRepository) {
        this.trendPointRepository = trendPointRepository;
        this.vibrationChannelDataRepository = vibrationChannelDataRepository;
        this.vibrationRepository = vibrationRepository;
    }

    /**
     * MAIN METHOD
     */
    public ChartDataDTO generateChartData(Long sensorId, Integer channelIndex, long timeWindowMs, int page, int size) {
        try {
            int effectiveSize = size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
            int effectivePage = Math.max(0, page);

            log.info("Fetching vibration data for sensorId={}, channelIndex={}, page={}, size={}",
                    sensorId, channelIndex, effectivePage, effectiveSize);

            if (timeWindowMs <= 0) {
                timeWindowMs = 2000;
            }

            if (sensorId == null || sensorId <= 0 || channelIndex == null || channelIndex < 1) {
                log.warn("Invalid parameters: sensorId={}, channelIndex={}", sensorId, channelIndex);
                return createEmptyChartData(sensorId, channelIndex);
            }

            Pageable pageable = PageRequest.of(effectivePage, effectiveSize, Sort.by("recordedAt").descending());
            Page<VibrationTrendPoint> pageResult = trendPointRepository
                    .findBySensorIdAndChannelIndex(sensorId, channelIndex, pageable);

            if (pageResult == null) {
                log.warn("Repository returned null page for sensorId={}, channelIndex={}", sensorId, channelIndex);
                return createEmptyChartData(sensorId, channelIndex);
            }

            List<VibrationTrendPoint> rawPoints = pageResult.getContent();
            if (rawPoints == null) {
                log.warn("Page content is null for sensorId={}, channelIndex={}", sensorId, channelIndex);
                return createEmptyChartData(sensorId, channelIndex);
            }

            if (!rawPoints.isEmpty()) {
                // Convert to mutable list before reversing to avoid UnsupportedOperationException
                rawPoints = new ArrayList<>(rawPoints);
                Collections.reverse(rawPoints);
            }
            log.info("Data points fetched: {}", rawPoints.size());
            log.debug("Raw points page content: {}", rawPoints);

            if (rawPoints.isEmpty()) {
                log.info("No data found for sensorId={}, channelIndex={}", sensorId, channelIndex);
                return createEmptyChartData(sensorId, channelIndex);
            }

            long latestTimestamp = rawPoints.get(rawPoints.size() - 1)
                    .getRecordedAt().atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
            long cutoffTimestamp = latestTimestamp - timeWindowMs;

            List<VibrationTrendPoint> filtered = new ArrayList<>();
            for (VibrationTrendPoint point : rawPoints) {
                if (point != null && point.getRecordedAt() != null) {
                    long epoch = point.getRecordedAt().atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
                    if (epoch >= cutoffTimestamp) {
                        filtered.add(point);
                    }
                }
            }

            log.debug("Filtered points count after time window {} ms: {}", timeWindowMs, filtered.size());

            if (filtered.isEmpty()) {
                log.warn("No trend points remain after time window filtering for sensorId={}, channelIndex={}",
                        sensorId, channelIndex);
                return createEmptyChartData(sensorId, channelIndex);
            }

            double[] rawAmplitudes = filtered.stream()
                    .mapToDouble(this::mapTrendPointToAmplitude)
                    .toArray();
            long[] timestamps = filtered.stream()
                    .mapToLong(p -> p.getRecordedAt().atZone(ZoneOffset.UTC).toInstant().toEpochMilli())
                    .toArray();

            if (rawAmplitudes == null || rawAmplitudes.length == 0) {
                log.warn("No amplitude data extracted for sensorId={}, channelIndex={}", sensorId, channelIndex);
                return createEmptyChartData(sensorId, channelIndex);
            }

            if (!isUniformSampling(timestamps)) {
                log.warn("Non-uniform sampling detected for sensorId={}, channelIndex={}", sensorId, channelIndex);
            }

            double[] fixedAmplitudes = prepareFixedSizeAmplitudes(rawAmplitudes);

            String channelName = mapChannelIndexToLabel(channelIndex);

            WaveformDataDTO waveformData = generateWaveformData(channelName, timestamps, rawAmplitudes);
            SpectrumDataDTO spectrumData = generateSpectrumData(channelName, fixedAmplitudes);
            ChannelStatsDTO stats = calculateChannelStats(channelName, rawAmplitudes, filtered.size(),
                    timestamps[0], timestamps[timestamps.length - 1]);
            SystemConfigDTO config = createSystemConfig(sensorId);

            ChartDataDTO chartData = new ChartDataDTO();
            chartData.setSensorId(sensorId.toString());
            chartData.setMachineId(sensorId.toString());
            chartData.setChannelIndex(channelIndex);
            chartData.setChannelName(channelName);
            chartData.setTimestamp(latestTimestamp);
            chartData.setApiStatus("OK");
            chartData.setWaveformData(waveformData);
            chartData.setSpectrumData(spectrumData);
            chartData.setChannelStats(stats);
            chartData.setSystemConfig(config);
            chartData.setAlarmLevel(getAlarmLevel(stats != null ? stats.getRmsValue() : 0.0));
            chartData.setStaleSignal(isStale(timestamps));
            chartData.setDeviceStatus("ONLINE");
            chartData.setFaultIndicator(getFault(stats));
            chartData.setDataIsLive(true);
            chartData.setViewMode("UI_NATIVE");

            return chartData;
        } catch (Exception e) {
            log.error("Error generating chart data for sensorId={}, channelIndex={}: {}", 
                    sensorId, channelIndex, e.getMessage(), e);
            return createEmptyChartData(sensorId, channelIndex);
        }
    }

    /**
     * Generate chart data for waveforms using raw vibration channel data
     */
    public ChartDataDTO generateWaveformChartData(Long sensorId, Integer channelIndex, long timeWindowMs, int page, int size) {
        try {
            int effectiveSize = size <= 0 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
            int effectivePage = Math.max(0, page);

            String machineId = sensorId.toString(); // sensorId is Long, machineId is String

            log.info("Fetching raw vibration data for machineId={}, channelIndex={}, page={}, size={}",
                    machineId, channelIndex, effectivePage, effectiveSize);

            if (timeWindowMs <= 0) {
                timeWindowMs = 2000;
            }

            if (sensorId == null || sensorId <= 0 || channelIndex == null || channelIndex < 1) {
                log.warn("Invalid parameters: sensorId={}, channelIndex={}", sensorId, channelIndex);
                return createEmptyChartData(sensorId, channelIndex);
            }

            // Get the latest timestamp for this machine
            Long maxTimestamp = vibrationRepository.findMaxTimestampByMachineId(machineId);
            if (maxTimestamp == null) {
                log.warn("No vibration data found for machineId={}", machineId);
                return createEmptyChartData(sensorId, channelIndex);
            }

            long cutoffTimestamp = maxTimestamp - timeWindowMs;

            // Fetch channel data with pagination
            List<com.test.entity.vibrationanalysis.VibrationChannelData> channelDataList =
                vibrationChannelDataRepository.findByMachineIdAndChannelIndexAndTimestampRange(
                    machineId, channelIndex, cutoffTimestamp, maxTimestamp);

            if (channelDataList == null || channelDataList.isEmpty()) {
                log.warn("No channel data found for machineId={}, channelIndex={}", machineId, channelIndex);
                return createEmptyChartData(sensorId, channelIndex);
            }

            // Apply pagination
            int startIndex = effectivePage * effectiveSize;
            int endIndex = Math.min(startIndex + effectiveSize, channelDataList.size());
            if (startIndex >= channelDataList.size()) {
                log.warn("Page {} exceeds available data ({} rows)", effectivePage, channelDataList.size());
                return createEmptyChartData(sensorId, channelIndex);
            }

            List<com.test.entity.vibrationanalysis.VibrationChannelData> pagedData =
                channelDataList.subList(startIndex, endIndex);

            // Extract timestamps and amplitudes
            long[] timestamps = pagedData.stream()
                    .mapToLong(data -> data.getVibrationData().getTimestampMs())
                    .toArray();
            double[] amplitudes = pagedData.stream()
                    .mapToDouble(com.test.entity.vibrationanalysis.VibrationChannelData::getValue)
                    .toArray();

            if (amplitudes == null || amplitudes.length == 0) {
                log.warn("No amplitude data extracted for machineId={}, channelIndex={}", machineId, channelIndex);
                return createEmptyChartData(sensorId, channelIndex);
            }

            String channelName = mapChannelIndexToLabel(channelIndex);

            WaveformDataDTO waveformData = generateWaveformData(channelName, timestamps, amplitudes);
            SpectrumDataDTO spectrumData = generateSpectrumData(channelName, prepareFixedSizeAmplitudes(amplitudes));
            ChannelStatsDTO stats = calculateChannelStats(channelName, amplitudes, pagedData.size(),
                    timestamps[0], timestamps[timestamps.length - 1]);
            SystemConfigDTO config = createSystemConfig(sensorId);

            ChartDataDTO chartData = new ChartDataDTO();
            chartData.setSensorId(sensorId.toString());
            chartData.setMachineId(machineId);
            chartData.setChannelIndex(channelIndex);
            chartData.setChannelName(channelName);
            chartData.setTimestamp(maxTimestamp);
            chartData.setApiStatus("OK");
            chartData.setWaveformData(waveformData);
            chartData.setSpectrumData(spectrumData);
            chartData.setChannelStats(stats);
            chartData.setSystemConfig(config);
            chartData.setAlarmLevel(getAlarmLevel(stats != null ? stats.getRmsValue() : 0.0));
            chartData.setStaleSignal(isStale(timestamps));
            chartData.setDeviceStatus("ONLINE");
            chartData.setFaultIndicator(getFault(stats));
            chartData.setDataIsLive(true);
            chartData.setViewMode("UI_NATIVE");

            return chartData;
        } catch (Exception e) {
            log.error("Error generating waveform chart data for sensorId={}, channelIndex={}: {}",
                    sensorId, channelIndex, e.getMessage(), e);
            return createEmptyChartData(sensorId, channelIndex);
        }
    }

    private double mapTrendPointToAmplitude(VibrationTrendPoint point) {
        if (point.getVrmsMmS() != null) {
            return point.getVrmsMmS();
        }
        if (point.getRmsG() != null) {
            return point.getRmsG();
        }
        return 0.0;
    }

    private double[] prepareFixedSizeAmplitudes(double[] amplitudes) {
        double[] fixedAmplitudes = new double[FFT_SIZE];
        int copyLength = Math.min(amplitudes.length, FFT_SIZE);
        System.arraycopy(amplitudes, 0, fixedAmplitudes, 0, copyLength);
        return fixedAmplitudes;
    }

    private boolean isUniformSampling(long[] timestamps) {
        if (timestamps == null || timestamps.length < 3) {
            return true;
        }
        long minInterval = Long.MAX_VALUE;
        long maxInterval = Long.MIN_VALUE;
        long total = 0;
        for (int i = 1; i < timestamps.length; i++) {
            long interval = timestamps[i] - timestamps[i - 1];
            if (interval < 0) {
                return false;
            }
            minInterval = Math.min(minInterval, interval);
            maxInterval = Math.max(maxInterval, interval);
            total += interval;
        }
        double average = total / (double) (timestamps.length - 1);
        double deviation = average <= 0 ? 0 : Math.max(Math.abs(maxInterval - average), Math.abs(minInterval - average)) / average;
        log.debug("Sampling intervals for sensorId={}, channelIndex={} average={}, min={}, max={}, deviation={}",
                timestamps.length, timestamps.length > 0 ? timestamps[0] : null, average, minInterval, maxInterval, deviation);
        return deviation <= 0.05;
    }

    private String mapChannelIndexToLabel(Integer channelIndex) {
        if (channelIndex == null || channelIndex < 1) {
            return "UNKNOWN";
        }
        return "CH" + (channelIndex - 1);
    }

    private String getAlarmLevel(double rms) {
        if (rms < 0.02) return "LOW";
        if (rms < 0.05) return "MEDIUM";
        return "HIGH";
    }

    private String isStale(long[] timestamps) {
        long now = System.currentTimeMillis();
        long last = timestamps[timestamps.length - 1];
        return (now - last > 5000) ? "YES" : "NO";
    }

    private String getFault(ChannelStatsDTO stats) {
        if (stats.getRmsValue() > 0.05) {
            return "FAULT";
        }
        return "NORMAL";
    }

    private WaveformDataDTO generateWaveformData(String channelName,
                                                 long[] timestamps,
                                                 double[] amplitudes) {
        int size = Math.min(timestamps.length, amplitudes.length);
        double[] x = new double[size];
        double[] y = new double[size];
        long[] ts = new long[size];
        double[] trimmedAmplitudes = Arrays.copyOf(amplitudes, size);

        for (int i = 0; i < size; i++) {
            ts[i] = timestamps[i];
            x[i] = timestamps[i];
            y[i] = trimmedAmplitudes[i];
        }

        long duration = size > 1 ? ts[size - 1] - ts[0] : 0;
        long captureStartTime = size > 0 ? ts[0] : 0;

        WaveformDataDTO dto = new WaveformDataDTO();
        dto.setChannelName(channelName);
        dto.setTimestamps(ts);
        dto.setAmplitudes(trimmedAmplitudes);
        dto.setX(x);
        dto.setY(y);
        dto.setUnit("mm/sec");
        dto.setSampleCount(size);
        dto.setDuration(duration);
        dto.setSamplingRate(SAMPLING_RATE);
        dto.setDownsamplingFactor(1);
        dto.setDataQuality("native");
        dto.setCaptureStartTime(captureStartTime);
        return dto;
    }

    private SpectrumDataDTO generateSpectrumData(String channelName, double[] values) {
        // values is already fixed to FFT_SIZE
        var fft = FFTUtil.fft(values);
        double[] magnitude = FFTUtil.getMagnitudeSpectrum(fft);
        double[] frequencies = FFTUtil.getFrequencies(FFT_SIZE, SAMPLING_RATE);

        SpectrumDataDTO dto = new SpectrumDataDTO();
        dto.setChannelName(channelName);
        dto.setFrequencies(frequencies);
        dto.setAmplitudes(magnitude);
        dto.setX(frequencies);
        dto.setY(magnitude);
        dto.setFrequencyResolution(SAMPLING_RATE / FFT_SIZE);
        dto.setUnit("mm/sec");
        dto.setAnalysisTime(System.currentTimeMillis());
        dto.setAnalysisType("FFT");
        dto.setMessage("Frequency domain data from trend points");
        return dto;
    }

    private ChannelStatsDTO calculateChannelStats(String channelName,
                                                  double[] values,
                                                  int dataCount,
                                                  long startTime,
                                                  long endTime) {
        if (values == null || values.length == 0) {
            log.warn("No values provided for channel stats calculation");
            return new ChannelStatsDTO();
        }

        double min = values[0];
        double max = values[0];
        double sum = 0;
        double sumSq = 0;

        for (double v : values) {
            if (!Double.isNaN(v) && !Double.isInfinite(v)) {
                min = Math.min(min, v);
                max = Math.max(max, v);
                sum += v;
                sumSq += v * v;
            }
        }

        double mean = sum / values.length;
        double rms = Math.sqrt(sumSq / values.length);
        
        if (Double.isNaN(mean) || Double.isInfinite(mean)) mean = 0.0;
        if (Double.isNaN(rms) || Double.isInfinite(rms)) rms = 0.0;

        ChannelStatsDTO stats = new ChannelStatsDTO();
        stats.setChannelName(channelName != null ? channelName : "UNKNOWN");
        stats.setDataCount(dataCount);
        stats.setMinValue(min);
        stats.setMaxValue(max);
        stats.setMeanValue(mean);
        stats.setRmsValue(rms);
        stats.setPeakToPeak(max - min);
        stats.setStartTime(startTime);
        stats.setEndTime(endTime);
        stats.setSamplingRate(SAMPLING_RATE);
        return stats;
    }

    private SystemConfigDTO createSystemConfig(Long sensorId) {
        SystemConfigDTO config = new SystemConfigDTO();
        config.setSystemStatus("ACTIVE");

        String machineId = sensorId.toString();
        List<Integer> channelIndices = vibrationChannelDataRepository.findDistinctChannelIndicesByMachineId(machineId);
        List<String> channelList = channelIndices == null || channelIndices.isEmpty()
                ? new ArrayList<>(DEFAULT_CHANNELS)
                : channelIndices.stream().map(idx -> "CH" + (idx - 1)).toList();

        config.setTotalChannels(channelList.size());
        config.setActiveChannels(channelList.size());
        config.setChannelList(channelList.toArray(new String[0]));
        config.setSamplingRate(SAMPLING_RATE);
        return config;
    }

    private ChartDataDTO createEmptyChartData(Long sensorId, Integer channelIndex) {
        ChartDataDTO empty = new ChartDataDTO();
        empty.setSensorId(sensorId != null ? sensorId.toString() : null);
        empty.setMachineId(sensorId != null ? sensorId.toString() : null);
        empty.setChannelIndex(channelIndex);
        empty.setChannelName(mapChannelIndexToLabel(channelIndex));
        empty.setApiStatus("ERROR");
        empty.setMessage("No trend point data available");
        return empty;
    }
    public WaveformResponseDTO generateWaveformResponse(Long sensorId, Integer channelIndex, long timeWindowMs, int page, int size) {
        try {
            ChartDataDTO chartData = generateWaveformChartData(sensorId, channelIndex, timeWindowMs, page, size);
            if (chartData == null) {
                log.warn("Chart data is null for waveform response");
                chartData = createEmptyChartData(sensorId, channelIndex);
            }
            
            WaveformResponseDTO response = new WaveformResponseDTO();
            response.setSensorId(chartData.getSensorId());
            response.setChannelIndex(chartData.getChannelIndex());
            response.setChannelName(chartData.getChannelName());
            response.setTimestamp(chartData.getTimestamp());
            response.setApiStatus(chartData.getApiStatus());
            response.setWaveformData(chartData.getWaveformData());
            response.setChannelStats(chartData.getChannelStats());
            response.setAlarmLevel(chartData.getAlarmLevel());
            response.setStaleSignal(chartData.getStaleSignal());
            response.setDeviceStatus(chartData.getDeviceStatus());
            response.setFaultIndicator(chartData.getFaultIndicator());
            response.setDataIsLive(chartData.isDataIsLive());
            response.setViewMode(chartData.getViewMode());
            response.setMessage(chartData.getMessage());
            return response;
        } catch (Exception e) {
            log.error("Error generating waveform response: {}", e.getMessage(), e);
            return createEmptyWaveformResponse(sensorId, channelIndex);
        }
    }

    /**
     * Generate spectrum response
     */
    public SpectrumResponseDTO generateSpectrumResponse(Long sensorId, Integer channelIndex, long timeWindowMs, int page, int size) {
        try {
            ChartDataDTO chartData = generateWaveformChartData(sensorId, channelIndex, timeWindowMs, page, size);
            if (chartData == null) {
                log.warn("Chart data is null for spectrum response");
                chartData = createEmptyChartData(sensorId, channelIndex);
            }
            
            SpectrumResponseDTO response = new SpectrumResponseDTO();
            response.setSensorId(chartData.getSensorId());
            response.setChannelIndex(chartData.getChannelIndex());
            response.setChannelName(chartData.getChannelName());
            response.setTimestamp(chartData.getTimestamp());
            response.setApiStatus(chartData.getApiStatus());
            response.setSpectrumData(chartData.getSpectrumData());
            response.setChannelStats(chartData.getChannelStats());
            response.setAlarmLevel(chartData.getAlarmLevel());
            response.setStaleSignal(chartData.getStaleSignal());
            response.setDeviceStatus(chartData.getDeviceStatus());
            response.setFaultIndicator(chartData.getFaultIndicator());
            response.setDataIsLive(chartData.isDataIsLive());
            response.setViewMode(chartData.getViewMode());
            response.setMessage(chartData.getMessage());
            return response;
        } catch (Exception e) {
            log.error("Error generating spectrum response: {}", e.getMessage(), e);
            return createEmptySpectrumResponse(sensorId, channelIndex);
        }
    }

    private WaveformResponseDTO createEmptyWaveformResponse(Long sensorId, Integer channelIndex) {
        WaveformResponseDTO response = new WaveformResponseDTO();
        response.setSensorId(sensorId != null ? sensorId.toString() : null);
        response.setChannelIndex(channelIndex);
        response.setChannelName(mapChannelIndexToLabel(channelIndex));
        response.setApiStatus("ERROR");
        response.setMessage("Failed to generate waveform response");
        return response;
    }

    private SpectrumResponseDTO createEmptySpectrumResponse(Long sensorId, Integer channelIndex) {
        SpectrumResponseDTO response = new SpectrumResponseDTO();
        response.setSensorId(sensorId != null ? sensorId.toString() : null);
        response.setChannelIndex(channelIndex);
        response.setChannelName(mapChannelIndexToLabel(channelIndex));
        response.setApiStatus("ERROR");
        response.setMessage("Failed to generate spectrum response");
        return response;
    }
}
