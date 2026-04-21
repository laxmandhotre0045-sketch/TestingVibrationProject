package com.test.adapter.vibrationanalysis;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.test.entity.vibrationanalysis.VibrationChannelData;
import com.test.entity.vibrationanalysis.VibrationData;
import com.test.entity.vibrationanalysis.VibrationTrendPoint;

/**
 * Adapter to convert legacy flat VibrationData models into channel-based VibrationTrendPoint rows.
 */
public final class VibrationDataToTrendPointAdapter {

    private VibrationDataToTrendPointAdapter() {
        // Utility class
    }

    public static List<VibrationTrendPoint> convert(VibrationData legacy) {
        if (legacy == null) {
            return List.of();
        }

        long defaultFileMetadataId = 0L;
        LocalDateTime recordedAt = LocalDateTime.ofInstant(Instant.ofEpochMilli(
                legacy.getTimestampMs() != null ? legacy.getTimestampMs() : System.currentTimeMillis()),
                ZoneOffset.UTC);

        List<VibrationTrendPoint> result = new ArrayList<>();
        if (legacy.getChannelData() != null && !legacy.getChannelData().isEmpty()) {
            legacy.getChannelData().stream()
                    .filter(cd -> cd != null && cd.getChannelIndex() != null)
                    .sorted(Comparator.comparing(VibrationChannelData::getChannelIndex))
                    .forEach(cd -> result.add(buildTrendPoint(legacy, cd.getChannelIndex(), recordedAt,
                            cd.getValue(), defaultFileMetadataId)));
            return result;
        }

        for (int channelIndex = 1; channelIndex <= 8; channelIndex++) {
            Double value = legacy.getChannelValue("CH" + (channelIndex - 1));
            result.add(buildTrendPoint(legacy, channelIndex, recordedAt, value, defaultFileMetadataId));
        }
        return result;
    }

    private static VibrationTrendPoint buildTrendPoint(VibrationData legacy,
                                                      int channelIndex,
                                                      LocalDateTime recordedAt,
                                                      Double value,
                                                      long fileMetadataId) {
        return VibrationTrendPoint.builder()
                .sensorId(Long.parseLong(legacy.getMachineId()))
                .channelIndex(channelIndex)
                .channelCountInFile(Math.max(8, legacy.getChannelData() == null ? 8 : legacy.getChannelData().size()))
                .fileMetadataId(fileMetadataId)
                .recordedAt(recordedAt)
                .vrmsMmS(value != null ? value : 0.0)
                .statusNormal(true)
                .build();
    }
}
