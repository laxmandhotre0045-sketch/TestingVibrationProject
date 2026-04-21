package com.test.entity.master;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class SensorType {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long sensorTypeId;
	
	private String sensorTypeName;
	
	
}
