package com.test.entity.vibrationanalysis;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Index;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Stores a single vibration channel value for a single timestamp row.
 */
@Entity
@Table(name = "vibration_channel_data", indexes = {
        @Index(name = "idx_vibration_channel_data_vibration", columnList = "vibration_id"),
        @Index(name = "idx_vibration_channel_data_channel", columnList = "channel_index")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VibrationChannelData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vibration_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private VibrationData vibrationData;

    @Column(name = "channel_index", nullable = false)
    private Integer channelIndex;

    @Column(name = "value")
    private Double value;
}
