package com.test.entity.vibrationanalysis;

import java.util.ArrayList;
import java.util.List;

import com.test.entity.master.Sensor;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vibration_data_collection_utility")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VIbreationDataCollectionUtility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "sensor_id", referencedColumnName = "macSensorId", unique = true)
    private Sensor sensorId;

    @Column(columnDefinition = "varchar(10) default '20'")
    @Builder.Default
    private String miniutes = "20";

    private String lor;
    private String fmax;
    private String ksps;
    @Column(name = "total_channel_count")
    private Integer totalChannelCount;
    @OneToMany(mappedBy = "collectionUtility", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SensorDaqChannelConfig> channelConfigs = new ArrayList<>();

    public void replaceChannelConfigs(List<SensorDaqChannelConfig> configs) {
        channelConfigs.clear();
        if (configs == null) {
            return;
        }
        for (SensorDaqChannelConfig c : configs) {
            c.setCollectionUtility(this);
            channelConfigs.add(c);
        }
    }
}
