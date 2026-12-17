package com.heartdisease.service.service;

import com.heartdisease.service.dto.HeartDiseasePredictionRequest;
import com.heartdisease.service.dto.HeartDiseasePredictionResponse;
import com.heartdisease.service.dto.ModelInfoResponse;
import com.heartdisease.service.engine.OnnxInferenceEngine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class HeartDiseasePredictionService {

    private static final Logger log = LoggerFactory.getLogger(HeartDiseasePredictionService.class);

    private static final List<String> GEN_FEATURES = List.of(
        "id", "age", "gender", "height", "weight", "ap_hi", "ap_lo", 
        "cholesterol", "gluc", "smoke", "alco", "active", "bmi"
    );

    private final OnnxInferenceEngine inferenceEngine;

    public HeartDiseasePredictionService(OnnxInferenceEngine inferenceEngine) {
        this.inferenceEngine = inferenceEngine;
    }

    public HeartDiseasePredictionResponse predict(HeartDiseasePredictionRequest request) {
        log.info("Processing heart disease prediction request for patient ID: {}", request.getId());

        float[] features = request.toFeatureArray();

        try {
            OnnxInferenceEngine.PredictionResult result = inferenceEngine.predict(features);
            int predictionLabel = result.getLabel();
            float probability = result.getProbability();
            boolean hasHeartDisease = (predictionLabel == 1);

            String riskLevel = determineRiskLevel(probability);
            List<String> suggestions = generatePersonalizedSuggestions(request);

            log.info("Prediction result for patient ID {}: label={}, probability={}, riskLevel={}", 
                     request.getId(), predictionLabel, probability, riskLevel);

            return new HeartDiseasePredictionResponse(
                predictionLabel,
                hasHeartDisease,
                probability,
                riskLevel,
                suggestions
            );
        } catch (Exception e) {
            log.error("Error during ONNX model prediction for patient ID: {}", request.getId(), e);
            throw new RuntimeException("Prediction engine execution failed: " + e.getMessage(), e);
        }
    }

    public ModelInfoResponse getModelInfo() {
        return new ModelInfoResponse(
            "General Heart Disease Classification Model",
            "XGBoost Classifier (ONNX Runtime)",
            "Microsoft ONNX Runtime Java Engine",
            GEN_FEATURES,
            GEN_FEATURES.size(),
            "1.0.0"
        );
    }

    private String determineRiskLevel(float probability) {
        if (probability < 0.35f) {
            return "LOW";
        } else if (probability < 0.70f) {
            return "MODERATE";
        } else {
            return "HIGH";
        }
    }

    private List<String> generatePersonalizedSuggestions(HeartDiseasePredictionRequest request) {
        List<String> suggestions = new ArrayList<>();

        if (request.getBmi() != null) {
            double bmi = request.getBmi();
            if (bmi < 18.5) {
                suggestions.add("Your BMI is low (< 18.5). Consider increasing calorie intake and consulting a nutritionist.");
            } else if (bmi > 25.0) {
                suggestions.add("Your BMI indicates overweight/obesity (> 25.0). Regular physical activity and dietary adjustments are recommended.");
            }
        }

        if (request.getApHi() != null && request.getApLo() != null) {
            double apHi = request.getApHi();
            double apLo = request.getApLo();
            if (apHi > 130.0 || apLo > 80.0) {
                suggestions.add("Your blood pressure is elevated (Systolic > 130 or Diastolic > 80). Reduce sodium intake and monitor blood pressure regularly.");
            }
        }

        if (request.getCholesterol() != null && request.getCholesterol() >= 2) {
            suggestions.add("Cholesterol level is above normal. Consider a low-saturated-fat diet and routine lipid panel tests.");
        }

        if (request.getGluc() != null && request.getGluc() >= 2) {
            suggestions.add("Glucose level is above normal. Limit refined sugars and consult a doctor regarding blood sugar management.");
        }

        if (request.getSmoke() != null && request.getSmoke() == 1) {
            suggestions.add("Smoking significantly increases cardiovascular risk. Cessation programs are strongly advised.");
        }

        if (request.getAlco() != null && request.getAlco() == 1) {
            suggestions.add("Reducing alcohol consumption helps protect heart health and maintain healthy blood pressure.");
        }

        if (request.getActive() != null && request.getActive() == 0) {
            suggestions.add("Incorporate at least 150 minutes of moderate aerobic physical activity into your weekly routine.");
        }

        if (suggestions.isEmpty()) {
            suggestions.add("Maintain your healthy lifestyle with balanced nutrition and regular cardiovascular checkups.");
        }

        return suggestions;
    }
}
