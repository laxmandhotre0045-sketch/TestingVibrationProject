package com.test.service.vibrationanalysis;


import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.test.entity.vibrationanalysis.VibrationData;
import com.test.repository.vibrationanalysis.VibrationRepository;

/**
 * VibrationService - Optimized for high-frequency data ingestion
 * Uses batch processing, async operations, and direct SQL inserts for maximum throughput
 */
@Service
public class VibrationService {

    private static final Logger log = LoggerFactory.getLogger(VibrationService.class);

    @Autowired
    private VibrationRepository vibrationRepository;

    private static final int BULK_INSERT_THRESHOLD = 1000; // Switch to bulk insert for large batches

    /**
     * Save single vibration record (synchronous)
     * Optimized for immediate persistence
     */
    @Transactional
    public VibrationData saveData(VibrationData data) {
        Long ts = normalizeTimestamp(data.getTimestampMs());
        if (ts == null || ts == 0) {
            ts = System.currentTimeMillis();
        }
        data.setTimestampMs(ts);
        
        return vibrationRepository.save(data);
    }

    /**
     * Batch insert (important for high-frequency data)
     * Uses optimized Hibernate batch processing with transaction management
     */
    @Transactional
    public List<VibrationData> saveBatch(List<VibrationData> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            return dataList;
        }

        long now = System.currentTimeMillis();
        long startTime = System.currentTimeMillis();

        // Normalize timestamps for all records
        for (VibrationData data : dataList) {
            Long ts = normalizeTimestamp(data.getTimestampMs());
            if (ts == null || ts == 0) {
                ts = now;
            }
            data.setTimestampMs(ts);
        }

        // Use bulk insert for large batches
        if (dataList.size() >= BULK_INSERT_THRESHOLD) {
            vibrationRepository.saveBatchOptimized(dataList);
        } else {
            vibrationRepository.saveAll(dataList);
        }
        
        vibrationRepository.flush();
        long duration = System.currentTimeMillis() - startTime;
        log.debug("Batch insert completed: {} records in {} ms (throughput: {:.0f} rec/sec)", 
                  dataList.size(), duration, dataList.size() * 1000.0 / duration);
        
        return dataList;
    }

    /**
     * Async batch insert - returns immediately, processes in background
     * Optimal for high-frequency continuous data streams
     */
    @Async("vibrationExecutor")
    @Transactional
    public void saveBatchAsync(List<VibrationData> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            return;
        }

        long now = System.currentTimeMillis();
        long startTime = System.currentTimeMillis();

        // Normalize timestamps
        for (VibrationData data : dataList) {
            Long ts = normalizeTimestamp(data.getTimestampMs());
            if (ts == null || ts == 0) {
                ts = now;
            }
            data.setTimestampMs(ts);
        }

        // Use bulk insert for large batches
        if (dataList.size() >= BULK_INSERT_THRESHOLD) {
            vibrationRepository.saveBatchOptimized(dataList);
        } else {
            vibrationRepository.saveAll(dataList);
        }
        
        vibrationRepository.flush();
        long duration = System.currentTimeMillis() - startTime;
        log.debug("Async batch insert completed: {} records in {} ms", dataList.size(), duration);
    }

    /**
     * Async batch insert with CompletableFuture for reactive handling
     */
    @Async("vibrationExecutor")
    public CompletableFuture<Integer> saveBatchAsyncFuture(List<VibrationData> dataList) {
        try {
            List<VibrationData> result = saveBatch(dataList);
            return CompletableFuture.completedFuture(result.size());
        } catch (Exception e) {
            log.error("Async batch future insert failed", e);
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Save single vibration record asynchronously - returns immediately
     */
    @Async("vibrationExecutor")
    public void saveDataAsync(VibrationData data) {
        Long ts = normalizeTimestamp(data.getTimestampMs());
        if (ts == null || ts == 0) {
            ts = System.currentTimeMillis();
        }
        data.setTimestampMs(ts);
        vibrationRepository.save(data);
    }

    /**
     * Normalize timestamp sent by client.
     * If it looks like seconds (less than 10^12), convert to milliseconds
     */
    private Long normalizeTimestamp(Long ts) {
        if (ts == null) {
            return null;
        }
        // Heuristic: values below 10^12 are probably seconds
        if (ts < 1_000_000_000_000L) {
            return ts * 1000;
        }
        return ts;
    }

    /**
     * Get data by time range with pagination
     */
    public List<VibrationData> getDataByTimeRange(String machineId, Long start, Long end) {
        return vibrationRepository.findByMachineIdAndTimestampMsBetween(machineId, start, end);
    }

    /**
     * Pagination query with optimized caching
     */
    public Page<VibrationData> getPaginatedData(String machineId, Pageable pageable) {
        return vibrationRepository.findByMachineId(machineId, pageable);
    }

    /**
     * Get latest data (top 100 records)
     */
    public List<VibrationData> getLatestData(String machineId) {
        return vibrationRepository.findTop100ByMachineIdOrderByTimestampMsDesc(machineId);
    }
}


