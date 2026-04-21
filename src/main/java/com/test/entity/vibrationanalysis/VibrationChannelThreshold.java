package com.test.entity.vibrationanalysis;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.test.entity.master.Sensor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Upper-bound style limits per sensor, DAQ column index, and metric (CBM dashboard bands).
 * Interpretation: value &gt;= {@code warningMax} → warning; else value &gt;= {@code cautionMax} → caution; else OK.
 */
@Entity
@Table(
        name = "vibration_channel_threshold",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_vibration_threshold_sensor_ch_metric",
                columnNames = {"sensor_id", "channel_index", "metric"}
        ),
        indexes = @Index(name = "idx_vibration_threshold_sensor", columnList = "sensor_id")
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VibrationChannelThreshold {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "sensor_id", referencedColumnName = "macSensorId", nullable = false)
    @JsonIgnore
    private Sensor sensor;

    /** 1-based index matching CSV / {@link VibrationTrendPoint#getChannelIndex()} */
    @Column(name = "channel_index", nullable = false)
    private Integer channelIndex;

    @Enumerated(EnumType.STRING)
    @Column(name = "metric", nullable = false, length = 32)
    private VibrationThresholdMetric metric;

    /** Yellow band: exceeded when value &gt;= this (if set) */
    @Column(name = "caution_max")
    private Double cautionMax;

    /** Red band: exceeded when value &gt;= this (if set); should be &gt;= cautionMax when both set */
    @Column(name = "warning_max")
    private Double warningMax;

    @Column(name = "enabled")
    @Builder.Default
    private Boolean enabled = Boolean.TRUE;
}
