package com.test.repository.vibrationanalysis;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.test.entity.vibrationanalysis.VibrationTrendPoint;
public interface VibrationTrendPointRepository extends JpaRepository<VibrationTrendPoint, Long> {
    List<VibrationTrendPoint> findBySensorIdOrderByRecordedAtDesc(Long sensorId);
    Page<VibrationTrendPoint> findBySensorIdAndChannelIndex(Long sensorId, Integer channelIndex, Pageable pageable);
    VibrationTrendPoint findTop1BySensorIdAndChannelIndexOrderByRecordedAtDesc(Long sensorId, Integer channelIndex);
    @Query("SELECT DISTINCT v.channelIndex FROM VibrationTrendPoint v WHERE v.sensorId = :sensorId ORDER BY v.channelIndex ASC")
    List<Integer> findDistinctChannelIndicesBySensorId(@Param("sensorId") Long sensorId);
}
