package com.test.service.vibrationanalysis.serviceimpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.test.DTO.vibrationanalysis.VibrationChannelThresholdItemDTO;
import com.test.entity.master.Sensor;
import com.test.entity.vibrationanalysis.VibrationChannelThreshold;
import com.test.entity.vibrationanalysis.VibrationThresholdMetric;
import com.test.repository.master.SensorRepository;
import com.test.repository.vibrationanalysis.VibrationChannelThresholdRepository;
import com.test.service.vibrationanalysis.VibrationChannelThresholdService;

@Service
public class VibrationChannelThresholdServiceImpl implements VibrationChannelThresholdService {

    private final VibrationChannelThresholdRepository thresholdRepository;
    private final SensorRepository sensorRepository;

    public VibrationChannelThresholdServiceImpl(
            VibrationChannelThresholdRepository thresholdRepository,
            SensorRepository sensorRepository) {
        this.thresholdRepository = thresholdRepository;
        this.sensorRepository = sensorRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<?> getThresholdsForSensor(String sensorId) {
        if (sensorId == null || sensorId.isBlank()) {
            return ResponseEntity.badRequest().body(error("sensorId is required"));
        }
        if (sensorRepository.findById(sensorId).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Sensor not found: " + sensorId));
        }
        List<VibrationChannelThreshold> rows = thresholdRepository.findBySensor_MacSensorIdOrderByChannelIndexAscMetricAsc(sensorId);
        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("sensorId", sensorId);
        body.put("thresholds", rows.stream().map(this::toMap).toList());
        return ResponseEntity.ok(body);
    }

    @Override
    @Transactional
    public ResponseEntity<?> replaceThresholdsForSensor(String sensorId, List<VibrationChannelThresholdItemDTO> thresholds) {
        if (sensorId == null || sensorId.isBlank()) {
            return ResponseEntity.badRequest().body(error("sensorId is required"));
        }
        Sensor sensor = sensorRepository.findById(sensorId).orElse(null);
        if (sensor == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Sensor not found: " + sensorId));
        }
        if (thresholds == null) {
            return ResponseEntity.badRequest().body(error("Request body must be a JSON array of threshold objects"));
        }

        try {
            validateBatch(thresholds);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(error(ex.getMessage()));
        }

        thresholdRepository.deleteBySensor_MacSensorId(sensorId);

        List<VibrationChannelThreshold> toSave = new ArrayList<>();
        for (VibrationChannelThresholdItemDTO dto : thresholds) {
            if (Boolean.FALSE.equals(dto.getEnabled())) {
                continue;
            }
            if (dto.getCautionMax() == null && dto.getWarningMax() == null) {
                continue;
            }
            toSave.add(VibrationChannelThreshold.builder()
                    .sensor(sensor)
                    .channelIndex(dto.getChannelIndex())
                    .metric(parseMetric(dto.getMetric()))
                    .cautionMax(dto.getCautionMax())
                    .warningMax(dto.getWarningMax())
                    .enabled(dto.getEnabled() == null || dto.getEnabled())
                    .build());
        }
        thresholdRepository.saveAll(toSave);

        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("message", "Thresholds saved");
        body.put("sensorId", sensorId);
        body.put("count", toSave.size());
        body.put("thresholds", toSave.stream().map(this::toMap).toList());
        return ResponseEntity.ok(body);
    }

    private void validateBatch(List<VibrationChannelThresholdItemDTO> thresholds) {
        Set<String> keys = new HashSet<>();
        for (VibrationChannelThresholdItemDTO dto : thresholds) {
            if (dto.getChannelIndex() == null) {
                throw new IllegalArgumentException("channelIndex is required for each threshold");
            }
            if (dto.getChannelIndex() < 1 || dto.getChannelIndex() > 32) {
                throw new IllegalArgumentException("channelIndex must be 1..32");
            }
            if (dto.getMetric() == null || dto.getMetric().isBlank()) {
                throw new IllegalArgumentException("metric is required for channel " + dto.getChannelIndex());
            }
            VibrationThresholdMetric m = parseMetric(dto.getMetric());
            String key = dto.getChannelIndex() + ":" + m.name();
            if (!keys.add(key)) {
                throw new IllegalArgumentException("Duplicate threshold for channel " + dto.getChannelIndex() + " metric " + m.name());
            }
            Double c = dto.getCautionMax();
            Double w = dto.getWarningMax();
            if (c != null && w != null && w < c) {
                throw new IllegalArgumentException("warningMax must be >= cautionMax for channel "
                        + dto.getChannelIndex() + " metric " + m.name());
            }
            boolean on = dto.getEnabled() == null || dto.getEnabled();
            if (on && c == null && w == null) {
                throw new IllegalArgumentException("At least one of cautionMax or warningMax is required when enabled for channel "
                        + dto.getChannelIndex() + " metric " + m.name());
            }
        }
    }

    private static VibrationThresholdMetric parseMetric(String raw) {
        try {
            return VibrationThresholdMetric.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid metric: " + raw + ". Use one of: "
                    + String.join(", ", java.util.Arrays.stream(VibrationThresholdMetric.values())
                    .map(Enum::name).toList()));
        }
    }

    private Map<String, Object> toMap(VibrationChannelThreshold e) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", e.getId());
        m.put("sensorId", e.getSensor().getMacSensorId());
        m.put("channelIndex", e.getChannelIndex());
        m.put("metric", e.getMetric().name());
        m.put("cautionMax", e.getCautionMax());
        m.put("warningMax", e.getWarningMax());
        m.put("enabled", e.getEnabled());
        return m;
    }

    private static Map<String, Object> error(String msg) {
        Map<String, Object> e = new HashMap<>();
        e.put("success", false);
        e.put("error", msg);
        return e;
    }
}
