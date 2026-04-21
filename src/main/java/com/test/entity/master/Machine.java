package com.test.entity.master;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(uniqueConstraints = { @UniqueConstraint(columnNames = { "plantId", "machineName" }) })
public class Machine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long machineId;

    private String machineName;

    @ManyToOne
    @JoinColumn(name = "plantId", nullable = false)
    @JsonIgnore
    private Plant plantId;

    @ManyToOne
    @JoinColumn(name = "areaId", nullable = false)
    @JsonIgnore
    private Area areaId;

    // ✅ ADD THIS
    @OneToMany(mappedBy = "machineInstId", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<Sensor> sensorList;

    public Machine(String machineName, Area areaId) {
        this.machineName = machineName;
        this.areaId = areaId;
        this.plantId = areaId.getPlant();
    }
}
