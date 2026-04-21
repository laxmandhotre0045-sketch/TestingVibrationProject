package com.test.repository.vibrationanalysis;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.test.entity.vibrationanalysis.VibrationChannelData;

public interface VibrationChannelDataRepository extends JpaRepository<VibrationChannelData, Long> {

    @Query("SELECT c FROM VibrationChannelData c " +
            "WHERE c.vibrationData.machineId = :machineId " +
            "AND c.channelIndex = :channelIndex " +
            "AND c.vibrationData.timestampMs BETWEEN :startTime AND :endTime " +
            "ORDER BY c.vibrationData.timestampMs ASC")
    List<VibrationChannelData> findByMachineIdAndChannelIndexAndTimestampRange(
            @Param("machineId") String machineId,
            @Param("channelIndex") Integer channelIndex,
            @Param("startTime") Long startTime,
            @Param("endTime") Long endTime
    );

    @Query("SELECT DISTINCT c.channelIndex FROM VibrationChannelData c " +
            "WHERE c.vibrationData.machineId = :machineId " +
            "ORDER BY c.channelIndex ASC")
    List<Integer> findDistinctChannelIndicesByMachineId(@Param("machineId") String machineId);

    @Query("SELECT c FROM VibrationChannelData c " +
            "WHERE c.vibrationData.machineId = :machineId " +
            "AND c.channelIndex = :channelIndex " +
            "ORDER BY c.vibrationData.timestampMs ASC")
    List<VibrationChannelData> findByMachineIdAndChannelIndex(
            @Param("machineId") String machineId,
            @Param("channelIndex") Integer channelIndex
    );
}
