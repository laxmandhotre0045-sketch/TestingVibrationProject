package com.test.repository.vibrationanalysis;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.test.entity.vibrationanalysis.VIbreationDataCollectionUtility;

@Repository
public interface VibrationDataCollectionUtilityRepository extends JpaRepository<VIbreationDataCollectionUtility, Long> {

    Optional<VIbreationDataCollectionUtility> findBySensorId_MacSensorId(String macSensorId);
}
