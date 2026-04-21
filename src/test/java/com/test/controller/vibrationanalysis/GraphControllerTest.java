package com.test.controller.vibrationanalysis;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.test.DTO.vibrationanalysis.WaveformResponseDTO;
import com.test.DTO.vibrationanalysis.SpectrumResponseDTO;
import com.test.DTO.vibrationanalysis.WaveformDataDTO;
import com.test.DTO.vibrationanalysis.SpectrumDataDTO;
import com.test.service.vibrationanalysis.VibrationAnalysisService;

@ExtendWith(MockitoExtension.class)
class GraphControllerTest {

    @Mock
    private VibrationAnalysisService analysisService;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        GraphController controller = new GraphController(analysisService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void shouldReturnWaveformDataWhenRequestIsValid() throws Exception {
        WaveformDataDTO waveform = new WaveformDataDTO();
        waveform.setChannelName("CH0");
        waveform.setUnit("mm/sec");
        WaveformResponseDTO waveformResponse = new WaveformResponseDTO();
        waveformResponse.setApiStatus("OK");
        waveformResponse.setWaveformData(waveform);
        waveformResponse.setChannelIndex(1);
        waveformResponse.setChannelName("CH0");

        when(analysisService.generateWaveformResponse(1L, 1, 2000L, 0, 2048)).thenReturn(waveformResponse);

        mockMvc.perform(get("/api/v1/graphs/time-waveform")
                .param("sensorId", "1")
                .param("channelIndex", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data.waveformData.channelName").value("CH0"))
                .andExpect(jsonPath("$.data.waveformData.unit").value("mm/sec"));
    }

    @Test
    void shouldReturnSpectrumDataWhenRequestIsValid() throws Exception {
        SpectrumDataDTO spectrum = new SpectrumDataDTO();
        spectrum.setChannelName("CH0");
        spectrum.setAnalysisType("FFT");
        SpectrumResponseDTO spectrumResponse = new SpectrumResponseDTO();
        spectrumResponse.setApiStatus("OK");
        spectrumResponse.setSpectrumData(spectrum);
        spectrumResponse.setChannelIndex(1);
        spectrumResponse.setChannelName("CH0");

        when(analysisService.generateSpectrumResponse(1L, 1, 2000L, 0, 2048)).thenReturn(spectrumResponse);

        mockMvc.perform(get("/api/v1/graphs/fft-spectrum")
                .param("sensorId", "1")
                .param("channelIndex", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data.spectrumData.channelName").value("CH0"))
                .andExpect(jsonPath("$.data.spectrumData.analysisType").value("FFT"));
    }

    @Test
    void shouldReturnBadRequestWhenSensorIdIsMissing() throws Exception {
        mockMvc.perform(get("/api/v1/graphs/time-waveform")
                .param("channelIndex", "1"))
                .andExpect(status().isBadRequest());
    }
}
