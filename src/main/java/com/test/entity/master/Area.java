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
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Area {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long areaId;

    private String areaName;
    
    @ManyToOne
    @JoinColumn(name = "plantId",nullable = false)
    @JsonIgnore
    private Plant plant;
    
    @OneToMany(mappedBy = "areaId", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Machine> machineList;
    
    public Area(String areaName,Plant plant)
    {
    	this.areaName = areaName;
    	this.plant = plant;
    }
}
