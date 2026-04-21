package com.test.repository.vibrationanalysis;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.test.entity.vibrationanalysis.VibrationData;

/**
 * VibrationRepository - Data access for vibration metadata rows.
 */
public interface VibrationRepository extends JpaRepository<VibrationData, Long> {

    /**
     * Get vibration metadata rows by machine and time range
     */
    @Query("SELECT v FROM VibrationData v WHERE v.machineId = :machineId AND v.timestampMs BETWEEN :startTime AND :endTime ORDER BY v.timestampMs")
    List<VibrationData> findByMachineIdAndTimestampMsBetween(
            @Param("machineId") String machineId,
            @Param("startTime") Long startTime,
            @Param("endTime") Long endTime
    );

    @Query("SELECT DISTINCT v.machineId FROM VibrationData v")
    List<String> findAllMachineIds();

    /**
     * Paginated query for large datasets
     */
    @Query("SELECT v FROM VibrationData v WHERE v.machineId = :machineId ORDER BY v.timestampMs DESC")
    Page<VibrationData> findByMachineId(
            @Param("machineId") String machineId,
            Pageable pageable
    );

    @Query("SELECT MAX(v.timestampMs) FROM VibrationData v WHERE v.machineId = :machineId")
    Long findMaxTimestampByMachineId(@Param("machineId") String machineId);

    /**
     * Get latest records for a machine
     */
    @Query("SELECT v FROM VibrationData v WHERE v.machineId = :machineId ORDER BY v.timestampMs DESC")
    List<VibrationData> findTop100ByMachineIdOrderByTimestampMsDesc(
            @Param("machineId") String machineId
    );

    long countByMachineId(String machineId);

    @Transactional
    @Modifying
    void deleteByMachineId(String machineId);

    default void saveBatchOptimized(List<VibrationData> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            return;
        }
        saveAll(dataList);
    }

    @Query("SELECT COUNT(v) FROM VibrationData v")
    long countTotal();

    @Query(value = "SELECT COUNT(*) FROM vibration_data", nativeQuery = true)
    long countTotalNative();
}