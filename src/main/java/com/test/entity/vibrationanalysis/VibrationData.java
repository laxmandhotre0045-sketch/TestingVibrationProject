package com.test.entity.vibrationanalysis;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * VibrationData - Entity representing vibration row metadata.
 * Raw channel values are stored in separate vibration_channel_data rows.
 */
@Entity
@Table(name = "vibration_data", indexes = {
        @Index(name = "idx_vibration_machine_time", columnList = "machine_id, timestamp_ms")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VibrationData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "machine_id", nullable = false)
    private String machineId;

    @Column(name = "timestamp_ms", nullable = false)
    private Long timestampMs;

    @OneToMany(mappedBy = "vibrationData", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("channelIndex ASC")
    @Builder.Default
    private List<VibrationChannelData> channelData = new ArrayList<>();

    public void addChannelValue(int channelIndex, Double value) {
        if (channelData == null) {
            channelData = new ArrayList<>();
        }
        VibrationChannelData channelEntry = VibrationChannelData.builder()
                .channelIndex(channelIndex)
                .value(value)
                .vibrationData(this)
                .build();
        channelData.add(channelEntry);
    }

    public Double getChannelValue(String channelName) {
        if (channelName == null || channelName.isBlank()) {
            return null;
        }
        String normalized = channelName.trim().toUpperCase();
        if (!normalized.startsWith("CH")) {
            return null;
        }
        try {
            int channelNumber = Integer.parseInt(normalized.substring(2));
            return getChannelValue(channelNumber + 1);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Double getChannelValue(int channelIndex) {
        if (channelData == null || channelIndex < 1) {
            return null;
        }
        return channelData.stream()
                .filter(c -> c != null && channelIndex == c.getChannelIndex())
                .map(VibrationChannelData::getValue)
                .findFirst()
                .orElse(null);
    }

    public Map<Integer, Double> getChannelValueMap() {
        Map<Integer, Double> valueMap = new LinkedHashMap<>();
        if (channelData == null) {
            return valueMap;
        }
        for (VibrationChannelData c : channelData) {
            if (c != null && c.getChannelIndex() != null) {
                valueMap.put(c.getChannelIndex(), c.getValue());
            }
        }
        return valueMap;
    }
}