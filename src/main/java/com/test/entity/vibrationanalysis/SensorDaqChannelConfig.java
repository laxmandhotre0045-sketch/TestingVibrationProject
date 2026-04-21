package com.test.entity.vibrationanalysis;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Maps one DAQ channel index (1-based) to a signal type for a sensor's acquisition utility.
 */
@Entity
@Table(
        name = "sensor_daq_channel_config",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_daq_channel_utility_index",
                columnNames = {"collection_utility_id", "channel_index"}
        )
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SensorDaqChannelConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "collection_utility_id", nullable = false)
    @JsonIgnore
    private VIbreationDataCollectionUtility collectionUtility;

    /** 1-based channel index (1–32) */
    @Column(name = "channel_index", nullable = false)
    private Integer channelIndex;

    @Enumerated(EnumType.STRING)
    @Column(name = "signal_type", nullable = false, length = 32)
    private DaqChannelSignalType signalType;

    /** Machine frame direction for this column (triax mount mapping); null = unspecified */
    @Enumerated(EnumType.STRING)
    @Column(name = "machine_axis", length = 24)
    private MachineVibrationAxis machineAxis;

    /** MEMS vs piezo etc.; null = unspecified */
    @Enumerated(EnumType.STRING)
    @Column(name = "transducer_type", length = 24)
    private VibrationTransducerType transducerType;
}
