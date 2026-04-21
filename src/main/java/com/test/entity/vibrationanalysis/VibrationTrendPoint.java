package com.test.entity.vibrationanalysis;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Trend metrics derived from vibration CSV (acceleration in g).
 * One row per channel per uploaded file.
 * <p>
 * CBM status flags (mutually exclusive when set from upload): {@code status_normal}, {@code status_warning},
 * {@code status_critical} — derived from {@link com.sensovibe.entity.vibrationanalysis.VibrationChannelThreshold}
 * (caution → warning; configured warning max → critical).
 */
@Entity
@Table(name = "vibration_trend_point", indexes = {
        @Index(name = "idx_vibration_trend_sensor_time", columnList = "sensor_id, recorded_at"),
        @Index(name = "idx_vibration_trend_file_metadata_id", columnList = "file_metadata_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VibrationTrendPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sensor_id", nullable = false)
    private Long sensorId;

    /** 1-based channel index within the file */
    @Column(name = "channel_index", nullable = false)
    private Integer channelIndex;

    /** Total channels declared for this file */
    @Column(name = "channel_count_in_file", nullable = false)
    private Integer channelCountInFile;

    /**
     * Link to single file record in vibration_file_metadata
     * to avoid duplicating file path/name for each channel trend row.
     */
    @Column(name = "file_metadata_id", nullable = false)
    private Long fileMetadataId;

    /** Signal type for this channel row (from DAQ utility at processing time). */
    @Enumerated(EnumType.STRING)
    @Column(name = "signal_type", length = 32)
    private DaqChannelSignalType signalType;

    /** Snapshot of machine-axis mapping at upload time (nullable for legacy rows). */
    @Enumerated(EnumType.STRING)
    @Column(name = "machine_axis", length = 24)
    private MachineVibrationAxis machineAxis;

    /** Snapshot of transducer type at upload time. */
    @Enumerated(EnumType.STRING)
    @Column(name = "transducer_type", length = 24)
    private VibrationTransducerType transducerType;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    /** Input vibration unit (acceleration) */
    @Column(name = "acceleration_unit", length = 16)
    @Builder.Default
    private String accelerationUnit = "g";

    /** RMS of acceleration (g) */
    @Column(name = "rms_g")
    private Double rmsG;

    /** Velocity RMS derived from acceleration (mm/s) */
    @Column(name = "vrms_mm_s")
    private Double vrmsMmS;

    /** Peak absolute acceleration in g (transient / shock indicator) */
    @Column(name = "transients_peak_g")
    private Double transientsPeakG;

    /** Fraction of samples near min/max (saturation / clipping proxy, 0–1) */
    @Column(name = "saturation_ratio")
    private Double saturationRatio;

    /** Crest factor: peak / RMS */
    @Column(name = "crest_factor")
    private Double crestFactor;

    /** Sample skewness of acceleration (g) */
    @Column(name = "skewness")
    private Double skewness;

    /** Estimated sample rate (Hz) used for VRMS integration; null if unknown */
    @Column(name = "estimated_sample_rate_hz")
    private Double estimatedSampleRateHz;

    /** Within configured thresholds (no caution / no critical breach). */
    @Column(name = "status_normal")
    private Boolean statusNormal;


    /** Caution band: value &gt;= cautionMax but below warningMax (yellow). */
    @Column(name = "status_warning")
    private Boolean statusWarning;

    /** Critical: value &gt;= warningMax on any evaluated metric (red). */
    @Column(name = "status_critical")
    private Boolean statusCritical;
}

