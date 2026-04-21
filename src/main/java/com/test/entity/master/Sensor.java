package com.test.entity.master;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Sensor {

    @Id
    private String macSensorId;

    @ManyToOne
    @JoinColumn(name = "sensorTypeId", nullable = false)
    @JsonIgnore
    private SensorType sensorTypeId;

    @ManyToOne
    @JoinColumn(name = "machineId", nullable = false)
    @JsonIgnore
    private Machine machineInstId;
}
