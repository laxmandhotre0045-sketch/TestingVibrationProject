package com.test.service.vibrationanalysis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.test.DTO.vibrationanalysis.ChartDataDTO;
import com.test.DTO.vibrationanalysis.SpectrumDataDTO;
import com.test.DTO.vibrationanalysis.WaveformDataDTO;
import com.test.entity.vibrationanalysis.VibrationTrendPoint;
import com.test.repository.vibrationanalysis.VibrationTrendPointRepository;

@ExtendWith(MockitoExtension.class)
class VibrationAnalysisServiceTest {

    @Mock
    private VibrationTrendPointRepository trendPointRepository;

    @InjectMocks
    private VibrationAnalysisService service;

    @Test
    void shouldReturnChartDataWithWaveformAndSpectrum() {
        LocalDateTime now = LocalDateTime.now();
        VibrationTrendPoint latest = VibrationTrendPoint.builder()
                .sensorId(1L)
                .channelIndex(1)
                .recordedAt(now)
                .vrmsMmS(1.2)
                .build();
        VibrationTrendPoint previous = VibrationTrendPoint.builder()
                .sensorId(1L)
                .channelIndex(1)
                .recordedAt(now.minusSeconds(1))
                .vrmsMmS(0.8)
                .build();

        Page<VibrationTrendPoint> page = new PageImpl<>(List.of(previous, latest), 
                PageRequest.of(0, 2048, Sort.by("recordedAt").descending()), 2);

        when(trendPointRepository.findBySensorIdAndChannelIndex(eq(1L), eq(1), 
                any(PageRequest.class))).thenReturn(page);

        ChartDataDTO chartData = service.generateChartData(1L, 1, 5000L, 0, 2048);

        assertThat(chartData).isNotNull();
        assertThat(chartData.getSensorId()).isEqualTo("1");
        assertThat(chartData.getApiStatus()).isEqualTo("OK");
        assertThat(chartData.getWaveformData()).isNotNull();
        assertThat(chartData.getWaveformData().getChannelName()).isEqualTo("CH0");
        assertThat(chartData.getSpectrumData()).isNotNull();
        assertThat(chartData.getSpectrumData().getAnalysisType()).isEqualTo("FFT");
        assertThat(chartData.getChannelStats().getDataCount()).isEqualTo(2);
    }

    @Test
    void shouldReturnErrorWhenNoTrendPointsFound() {
        Page<VibrationTrendPoint> emptyPage = new PageImpl<>(List.of(), 
                PageRequest.of(0, 2048, Sort.by("recordedAt").descending()), 0);

        when(trendPointRepository.findBySensorIdAndChannelIndex(eq(1L), eq(1), 
                any(PageRequest.class))).thenReturn(emptyPage);

        ChartDataDTO chartData = service.generateChartData(1L, 1, 5000L, 0, 2048);

        assertThat(chartData).isNotNull();
        assertThat(chartData.getApiStatus()).isEqualTo("ERROR");
    }
}
