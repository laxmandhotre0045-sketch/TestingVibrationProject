package com.test.repository.vibrationanalysis;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.test.entity.vibrationanalysis.VibrationChannelThreshold;

@Repository
public interface VibrationChannelThresholdRepository extends JpaRepository<VibrationChannelThreshold, Long> {

    List<VibrationChannelThreshold> findBySensor_MacSensorIdOrderByChannelIndexAscMetricAsc(String sensorId);

    void deleteBySensor_MacSensorId(String sensorId);
}
