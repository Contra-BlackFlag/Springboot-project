package com.heartdisease.service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.heartdisease.service.dto.HeartDiseasePredictionRequest;
import com.heartdisease.service.dto.HeartDiseasePredictionResponse;
import com.heartdisease.service.dto.ModelInfoResponse;
import com.heartdisease.service.service.HeartDiseasePredictionService;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HeartDiseaseController.class)
public class HeartDiseaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private HeartDiseasePredictionService predictionService;

    @Test
    public void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/v1/heart-disease/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("heart-disease-service"));
    }

    @Test
    public void testModelInfoEndpoint() throws Exception {
        ModelInfoResponse info = new ModelInfoResponse(
                "General Heart Disease Classification Model",
                "XGBoost Classifier (ONNX Runtime)",
                "Microsoft ONNX Runtime Java Engine",
                List.of("id", "age"),
                13,
                "1.0.0"
        );
        Mockito.when(predictionService.getModelInfo()).thenReturn(info);

        mockMvc.perform(get("/api/v1/heart-disease/model-info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value("1.0.0"))
                .andExpect(jsonPath("$.totalFeatures").value(13));
    }

    @Test
    public void testPredictEndpoint_Success() throws Exception {
        HeartDiseasePredictionRequest request = new HeartDiseasePredictionRequest(
                1.0, 50.0, 1, 165.0, 70.0, 120.0, 80.0, 1, 1, 0, 0, 1, 25.7
        );

        HeartDiseasePredictionResponse mockResponse = new HeartDiseasePredictionResponse(
                1, true, 0.95f, "HIGH", List.of("Maintain healthy diet")
        );

        Mockito.when(predictionService.predict(any())).thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/heart-disease/predict")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prediction").value(1))
                .andExpect(jsonPath("$.hasHeartDisease").value(true))
                .andExpect(jsonPath("$.riskLevel").value("HIGH"));
    }

    @Test
    public void testPredictEndpoint_ValidationError() throws Exception {
        HeartDiseasePredictionRequest invalidRequest = new HeartDiseasePredictionRequest();
        // Missing required fields

        mockMvc.perform(post("/api/v1/heart-disease/predict")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Error"));
    }
}
