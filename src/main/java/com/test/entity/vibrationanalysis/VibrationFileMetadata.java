package com.test.entity.vibrationanalysis;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "vibration_file_metadata")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VibrationFileMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sensor_id", nullable = false)
    private Long sensorId;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "original_file_name", nullable = false, length = 255)
    private String originalFileName;

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "file_date", nullable = false)
    private LocalDate fileDate;

    @Column(name = "file_time", nullable = false)
    private LocalDateTime fileTime;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "content_type", length = 100)
    private String contentType;

    @Column(name = "channel_count")
    private Integer channelCount;

    @Column(name = "channel_layout_json", columnDefinition = "TEXT")
    private String channelLayoutJson;
}
