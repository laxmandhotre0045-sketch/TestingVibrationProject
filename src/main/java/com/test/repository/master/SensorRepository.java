package com.test.repository.master;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.test.entity.master.Sensor;

@Repository
public interface SensorRepository extends JpaRepository<Sensor, String> {
}
