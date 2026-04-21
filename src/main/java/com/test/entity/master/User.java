package com.test.entity.master;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"company", "role"})          // 🚫 avoid recursion
@EqualsAndHashCode(exclude = {"company", "role"}) // 🚫 avoid stackoverflow in sets/maps
@Table(name = "users") // avoid conflict with SQL reserved keyword
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    private String name;
    private String userName;
    private String password;
    private String userEmail;
    private String userPhone;

    @ManyToOne
    @JoinColumn(name = "companyId", nullable = false)
    @JsonIgnore
    private Company company;

    @ManyToOne
    @JoinColumn(name = "roleId", nullable = false)
    @JsonIgnore
    private Role role;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
