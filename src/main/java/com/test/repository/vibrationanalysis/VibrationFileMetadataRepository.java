package com.test.repository.vibrationanalysis;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.test.entity.vibrationanalysis.VibrationFileMetadata;

@Repository
public interface VibrationFileMetadataRepository extends JpaRepository<VibrationFileMetadata, Long> {
    
    List<VibrationFileMetadata> findBySensorId(Long sensorId);
    
    List<VibrationFileMetadata> findBySensorIdAndFileDate(Long sensorId, LocalDate fileDate);
    
    Optional<VibrationFileMetadata> findBySensorIdAndFileName(Long sensorId, String fileName);
    
    List<VibrationFileMetadata> findByFileDate(LocalDate fileDate);
    
    // Time series queries
    List<VibrationFileMetadata> findBySensorIdAndFileTimeBetween(
            Long sensorId, LocalDateTime startTime, LocalDateTime endTime);
    
    @Query("SELECT v FROM VibrationFileMetadata v WHERE v.sensorId = :sensorId " +
           "AND v.fileTime >= :startTime AND v.fileTime <= :endTime " +
           "ORDER BY v.fileTime ASC")
    List<VibrationFileMetadata> findTimeSeriesData(
            @Param("sensorId") String sensorId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}
