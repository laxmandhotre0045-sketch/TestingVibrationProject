package com.test.service.vibrationanalysis.serviceimpl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.test.DTO.vibrationanalysis.ApiResponse;
import com.test.entity.vibrationanalysis.DaqChannelSignalType;
import com.test.entity.vibrationanalysis.MachineVibrationAxis;
import com.test.entity.vibrationanalysis.SensorDaqChannelConfig;
import com.test.entity.vibrationanalysis.VIbreationDataCollectionUtility;
import com.test.entity.vibrationanalysis.VibrationChannelThreshold;
import com.test.entity.vibrationanalysis.VibrationData;
import com.test.entity.vibrationanalysis.VibrationFileMetadata;
import com.test.entity.vibrationanalysis.VibrationTransducerType;
import com.test.entity.vibrationanalysis.VibrationTrendPoint;
import com.test.repository.vibrationanalysis.VibrationChannelThresholdRepository;
import com.test.repository.vibrationanalysis.VibrationDataCollectionUtilityRepository;
import com.test.repository.vibrationanalysis.VibrationFileMetadataRepository;
import com.test.repository.vibrationanalysis.VibrationRepository;
import com.test.repository.vibrationanalysis.VibrationTrendPointRepository;
import com.test.service.vibrationanalysis.serviceinterfaces.VibrationCsvTrendService;
import com.test.utils.vibrationanalysis.VibrationCsvParser;
import com.test.utils.vibrationanalysis.VibrationTrendCbmStatusHelper;
import com.test.utils.vibrationanalysis.VibrationTrendMetricsCalculator;

import jakarta.annotation.PostConstruct;

@Service
public class VibrationCsvTrendServiceImpl implements VibrationCsvTrendService {

    private final VibrationTrendPointRepository trendPointRepository;
    private final VibrationFileMetadataRepository fileMetadataRepository;
    private final VibrationDataCollectionUtilityRepository daqUtilityRepository;
    private final VibrationChannelThresholdRepository channelThresholdRepository;
    private final VibrationRepository vibrationRepository;
    private final ObjectMapper objectMapper;

    @Value("${vibration.csv.storage.path:./vibration-csv-files}")
    private String baseStoragePath;

    private Path resolvedBasePath;

    public VibrationCsvTrendServiceImpl(
            VibrationTrendPointRepository trendPointRepository,
            VibrationFileMetadataRepository fileMetadataRepository,
            VibrationDataCollectionUtilityRepository daqUtilityRepository,
            VibrationChannelThresholdRepository channelThresholdRepository,
            VibrationRepository vibrationRepository,
            ObjectMapper objectMapper) {
        this.trendPointRepository = trendPointRepository;
        this.fileMetadataRepository = fileMetadataRepository;
        this.daqUtilityRepository = daqUtilityRepository;
        this.channelThresholdRepository = channelThresholdRepository;
        this.vibrationRepository = vibrationRepository;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void initBasePath() {
        try {
            Path basePath = Paths.get(baseStoragePath);
            if (!basePath.isAbsolute()) {
                resolvedBasePath = Paths.get(System.getProperty("user.dir")).resolve(basePath).normalize();
            } else {
                resolvedBasePath = basePath.normalize();
            }
            if (!Files.exists(resolvedBasePath)) {
                Files.createDirectories(resolvedBasePath);
            }
        } catch (Exception e) {
            throw new RuntimeException("vibration.csv.storage.path initialization failed", e);
        }
    }

    @Override
    @Transactional
    public ResponseEntity<?> uploadCsvAndSaveTrends(String sensorId, int channelCount, MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest().body(ApiResponse.failure("INVALID_INPUT", "File is required"));
            }
            if (sensorId == null || sensorId.isBlank()) {
                return ResponseEntity.badRequest().body(ApiResponse.failure("INVALID_INPUT", "sensorId is required"));
            }
            if (channelCount < 1) {
                return ResponseEntity.badRequest().body(ApiResponse.failure("INVALID_INPUT", "channelCount must be >= 1"));
            }
            String original = file.getOriginalFilename();
            if (original == null || !original.toLowerCase().endsWith(".csv")) {
                return ResponseEntity.badRequest().body(ApiResponse.failure("INVALID_INPUT", "Only .csv files are allowed"));
            }

            LocalDateTime now = LocalDateTime.now();
            LocalDate fileDate = now.toLocalDate();
            String dateFolder = fileDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String dateInName = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String timeInName = now.format(DateTimeFormatter.ofPattern("HH-mm-ss"));

            Path sensorPath = resolvedBasePath.resolve(sensorId);
            Path datePath = sensorPath.resolve(dateFolder);
            Files.createDirectories(datePath);

            String uniqueName = dateInName + "_" + timeInName + "_" + UUID.randomUUID() + "_" + original;
            Path filePath = datePath.resolve(uniqueName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            VIbreationDataCollectionUtility daqUtility = daqUtilityRepository
                    .findBySensorId_MacSensorId(sensorId)
                    .orElse(null);

            List<SensorDaqChannelConfig> sortedConfigs = new ArrayList<>();
            if (daqUtility != null && daqUtility.getChannelConfigs() != null && !daqUtility.getChannelConfigs().isEmpty()) {
                sortedConfigs.addAll(daqUtility.getChannelConfigs());
                sortedConfigs.sort(Comparator.comparing(SensorDaqChannelConfig::getChannelIndex));
                if (sortedConfigs.size() != channelCount) {
                    return ResponseEntity.badRequest().body(ApiResponse.failure("INVALID_INPUT",
                            "CSV channelCount (" + channelCount + ") does not match DAQ utility mapping ("
                                    + sortedConfigs.size() + " channels). Sync edge column count with server config."));
                }
                for (int i = 0; i < sortedConfigs.size(); i++) {
                    if (sortedConfigs.get(i).getChannelIndex() != i + 1) {
                        return ResponseEntity.badRequest().body(ApiResponse.failure("INVALID_INPUT",
                                "DAQ utility channel indices must be consecutive 1.." + sortedConfigs.size()));
                    }
                }
            }

            String channelLayoutJson = null;
            List<Map<String, Object>> channelLayoutResponse = new ArrayList<>();
            if (!sortedConfigs.isEmpty()) {
                for (SensorDaqChannelConfig c : sortedConfigs) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("channelIndex", c.getChannelIndex());
                    row.put("signalType", c.getSignalType().name());
                    if (c.getMachineAxis() != null) {
                        row.put("machineAxis", c.getMachineAxis().name());
                    }
                    if (c.getTransducerType() != null) {
                        row.put("transducerType", c.getTransducerType().name());
                    }
                    channelLayoutResponse.add(row);
                }
                channelLayoutJson = objectMapper.writeValueAsString(channelLayoutResponse);
            }

            // Save one file metadata record (single source of truth for file path/name)
            VibrationFileMetadata fileMetadata = VibrationFileMetadata.builder()
                    .sensorId(Long.parseLong(sensorId))
                    .fileName(uniqueName)
                    .originalFileName(original)
                    .filePath(filePath.toString())
                    .fileSize(file.getSize())
                    .fileDate(fileDate)
                    .fileTime(now)
                    .uploadedAt(now)
                    .contentType(file.getContentType())
                    .channelCount(channelCount)
                    .channelLayoutJson(channelLayoutJson)
                    .build();
            VibrationFileMetadata savedMetadata = fileMetadataRepository.save(fileMetadata);

            VibrationCsvParser.ParsedCsv parsed = VibrationCsvParser.parse(
                    Files.newInputStream(filePath), channelCount);

            if (parsed.channels().size() != channelCount) {
                return ResponseEntity.badRequest().body(ApiResponse.failure("INVALID_INPUT", "Parsed channel count mismatch"));
            }

            List<VibrationData> vibrationDataRows = new ArrayList<>();
            int rowCount = parsed.timeSeconds().length;
            for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
                VibrationData row = VibrationData.builder()
                        .machineId(sensorId)
                        .timestampMs(Math.round(parsed.timeSeconds()[rowIndex] * 1000))
                        .build();
                for (int channelIndex = 0; channelIndex < channelCount; channelIndex++) {
                    row.addChannelValue(channelIndex + 1, parsed.channels().get(channelIndex)[rowIndex]);
                }
                vibrationDataRows.add(row);
            }
            vibrationRepository.saveAll(vibrationDataRows);

            List<VibrationChannelThreshold> allThresholds =
                    channelThresholdRepository.findBySensor_MacSensorIdOrderByChannelIndexAscMetricAsc(sensorId);
            Map<Integer, List<VibrationChannelThreshold>> thresholdsByChannel = allThresholds.stream()
                    .collect(Collectors.groupingBy(VibrationChannelThreshold::getChannelIndex));

            Double sampleRate = null;
            if (parsed.timeSeconds() != null) {
                sampleRate = VibrationTrendMetricsCalculator.estimateSampleRateFromTime(parsed.timeSeconds());
            }

            List<VibrationTrendPoint> saved = new ArrayList<>();
            int chIdx = 1;
            for (double[] accG : parsed.channels()) {
                DaqChannelSignalType signalType = sortedConfigs.isEmpty()
                        ? null
                        : sortedConfigs.get(chIdx - 1).getSignalType();
                MachineVibrationAxis machineAxis = sortedConfigs.isEmpty()
                        ? null
                        : sortedConfigs.get(chIdx - 1).getMachineAxis();
                VibrationTransducerType transducerType = sortedConfigs.isEmpty()
                        ? null
                        : sortedConfigs.get(chIdx - 1).getTransducerType();

                Double rmsG = null;
                Double vrmsMmS = null;
                Double transientsPeakG = null;
                Double saturationRatio = null;
                Double crestFactor = null;
                Double skewness = null;
                Double estFs = null;
                String accelUnit = null;

                if (signalType == null || signalType == DaqChannelSignalType.VIBRATION) {
                    VibrationTrendMetricsCalculator.TrendMetrics m =
                            VibrationTrendMetricsCalculator.compute(accG, sampleRate);
                    rmsG = m.rmsG();
                    vrmsMmS = Double.isNaN(m.vrmsMmS()) ? null : m.vrmsMmS();
                    transientsPeakG = m.transientsPeakG();
                    saturationRatio = Double.isNaN(m.saturationRatio()) ? null : m.saturationRatio();
                    crestFactor = Double.isNaN(m.crestFactor()) ? null : m.crestFactor();
                    skewness = Double.isNaN(m.skewness()) ? null : m.skewness();
                    estFs = m.estimatedSampleRateHz();
                    accelUnit = "g";
                }

                VibrationTrendPoint metricsProbe = VibrationTrendPoint.builder()
                        .rmsG(rmsG)
                        .vrmsMmS(vrmsMmS)
                        .transientsPeakG(transientsPeakG)
                        .saturationRatio(saturationRatio)
                        .crestFactor(crestFactor)
                        .skewness(skewness)
                        .build();

                var worst = VibrationTrendCbmStatusHelper.worstBandForChannel(
                        metricsProbe,
                        thresholdsByChannel.getOrDefault(chIdx, List.of()));

                var rowBuilder = VibrationTrendPoint.builder()
                        .sensorId(Long.parseLong(sensorId))
                        .channelIndex(chIdx)
                        .channelCountInFile(channelCount)
                        .fileMetadataId(savedMetadata.getId())
                        .signalType(signalType)
                        .machineAxis(machineAxis)
                        .transducerType(transducerType)
                        .recordedAt(now)
                        .accelerationUnit(accelUnit)
                        .rmsG(rmsG)
                        .vrmsMmS(vrmsMmS)
                        .transientsPeakG(transientsPeakG)
                        .saturationRatio(saturationRatio)
                        .crestFactor(crestFactor)
                        .skewness(skewness)
                        .estimatedSampleRateHz(estFs);
                VibrationTrendCbmStatusHelper.applyStatusFlags(rowBuilder, worst);
                saved.add(rowBuilder.build());
                chIdx++;
            }
            trendPointRepository.saveAll(saved);

            List<Map<String, Object>> trendPayload = new ArrayList<>();
            for (VibrationTrendPoint p : saved) {
                trendPayload.add(trendToMap(p));
            }

            Map<String, Object> body = new HashMap<>();
            body.put("sensorId", sensorId);
            body.put("channelCount", channelCount);
            body.put("metadataId", savedMetadata.getId());
            body.put("storedFileName", uniqueName);
            body.put("filePath", filePath.toString());
            body.put("channelLayout", channelLayoutResponse.isEmpty() ? null : channelLayoutResponse);
            body.put("trendPoints", trendPayload);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("CSV saved and trend points recorded", body));

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.failure("INVALID_INPUT", "Failed to read CSV: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.failure("ERROR", "Unexpected error: " + e.getMessage()));
        }
    }

    private static Map<String, Object> trendToMap(VibrationTrendPoint p) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", p.getId());
        m.put("fileMetadataId", p.getFileMetadataId());
        m.put("channelIndex", p.getChannelIndex());
        m.put("signalType", p.getSignalType() != null ? p.getSignalType().name() : null);
        m.put("machineAxis", p.getMachineAxis() != null ? p.getMachineAxis().name() : null);
        m.put("transducerType", p.getTransducerType() != null ? p.getTransducerType().name() : null);
        m.put("rmsG", p.getRmsG());
        m.put("vrmsMmS", p.getVrmsMmS());
        m.put("transientsPeakG", p.getTransientsPeakG());
        m.put("saturationRatio", p.getSaturationRatio());
        m.put("crestFactor", p.getCrestFactor());
        m.put("skewness", p.getSkewness());
        m.put("estimatedSampleRateHz", p.getEstimatedSampleRateHz());
        m.put("recordedAt", p.getRecordedAt().toString());
        m.put("statusNormal", p.getStatusNormal());
        m.put("statusWarning", p.getStatusWarning());
        m.put("statusCritical", p.getStatusCritical());
        return m;
    }

}
