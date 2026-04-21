package com.test.repository.vibrationanalysis;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.test.entity.vibrationanalysis.SensorDaqChannelConfig;

public interface SensorDaqChannelConfigRepository extends JpaRepository<SensorDaqChannelConfig, Long> {

    @Query("SELECT c FROM SensorDaqChannelConfig c " +
            "WHERE c.collectionUtility.sensorId.macSensorId = :macSensorId " +
            "ORDER BY c.channelIndex ASC")
    List<SensorDaqChannelConfig> findByMacSensorIdOrderByChannelIndex(@Param("macSensorId") String macSensorId);
}
