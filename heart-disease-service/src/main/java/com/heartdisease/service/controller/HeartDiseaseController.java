package com.heartdisease.service.controller;

import com.heartdisease.service.dto.HeartDiseasePredictionRequest;
import com.heartdisease.service.dto.HeartDiseasePredictionResponse;
import com.heartdisease.service.dto.ModelInfoResponse;
import com.heartdisease.service.service.HeartDiseasePredictionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/heart-disease")
@Tag(name = "Heart Disease Prediction API", description = "Endpoints for ML-based heart disease risk prediction and model metadata")
@CrossOrigin(origins = "*")
public class HeartDiseaseController {

    private final HeartDiseasePredictionService predictionService;

    public HeartDiseaseController(HeartDiseasePredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @PostMapping("/predict")
    @Operation(summary = "Predict Heart Disease Risk", description = "Evaluates patient metrics using the ONNX-converted general heart disease model.")
    public ResponseEntity<HeartDiseasePredictionResponse> predict(@Valid @RequestBody HeartDiseasePredictionRequest request) {
        HeartDiseasePredictionResponse response = predictionService.predict(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/model-info")
    @Operation(summary = "Get Model Information", description = "Returns metadata regarding the underlying machine learning model.")
    public ResponseEntity<ModelInfoResponse> getModelInfo() {
        return ResponseEntity.ok(predictionService.getModelInfo());
    }

    @GetMapping("/health")
    @Operation(summary = "Service Health Check", description = "Quick status endpoint for microservice health verification.")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "heart-disease-service",
            "modelEngine", "ONNX Runtime Java"
        ));
    }
}
