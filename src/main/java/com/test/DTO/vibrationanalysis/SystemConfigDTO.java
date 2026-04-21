package com.test.DTO.vibrationanalysis;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * SystemConfigDTO - System configuration and status information
 * Displays on the left sidebar in the UI
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class SystemConfigDTO {
    
    private String systemStatus;          // "ACTIVE" | "INACTIVE" | "ERROR"
    private int totalChannels;            // 8
    private int activeChannels;           // Number of currently active channels
    private String[] channelList;         // ["CH0", "CH1", ..., "CH7"]
    private double samplingRate;          // 12800 Hz
    private int bufferSize;               // 2176 samples
    private double frequencyRangeMin;     // 20 Hz
    private double frequencyRangeMax;     // 5000 Hz
    private String property;              // "velocity" | "acceleration"
    private String unit;                  // "mm/sec"
    
    // Packet Statistics
    private long packetsReceived;
    private long packetsFailed;
    private long totalBytes;
    
    // Scheduled Saves
    private String saveInterval;          // e.g., "every 30s"
    private long samplesPerFile;          // e.g., 2176
    private int filesSaved;
    private long retentionDays;           // e.g., 3
    private String fileFormat;            // "csv"
    
    // Storage Info
    private String storagePath;
    private double storageSizeGB;
    private double storageUsedPercent;
    
    // Uploads
    private int uploadsOK;
    private int uploadsFailed;
    private String lastUploadTime;
}
