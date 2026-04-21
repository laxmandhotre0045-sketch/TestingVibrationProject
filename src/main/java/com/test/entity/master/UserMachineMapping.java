package com.test.entity.master;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "user_machine_mapping",
        uniqueConstraints = @UniqueConstraint(columnNames = {"userId", "machineId"})
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserMachineMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // user who is allowed to access this machine
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userId", nullable = false)
    @JsonIgnore
    private User user;

    // allowed machine
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "machineId", nullable = false)
    private Machine machine;

    // optional approval tracking
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approvedByUserId")
    @JsonIgnore
    private User approvedBy;

    private LocalDateTime approvedAt;

    // optional: enable/disable without deleting
    // private Boolean active = true;
}
