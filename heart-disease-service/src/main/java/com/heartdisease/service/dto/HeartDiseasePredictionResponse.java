package com.heartdisease.service.dto;

import java.time.Instant;
import java.util.List;

public class HeartDiseasePredictionResponse {

    private Integer prediction;
    private Boolean hasHeartDisease;
    private Float riskProbability;
    private String riskLevel;
    private List<String> personalizedSuggestions;
    private Instant timestamp;

    public HeartDiseasePredictionResponse() {
        this.timestamp = Instant.now();
    }

    public HeartDiseasePredictionResponse(Integer prediction, Boolean hasHeartDisease, Float riskProbability, 
                                          String riskLevel, List<String> personalizedSuggestions) {
        this.prediction = prediction;
        this.hasHeartDisease = hasHeartDisease;
        this.riskProbability = riskProbability;
        this.riskLevel = riskLevel;
        this.personalizedSuggestions = personalizedSuggestions;
        this.timestamp = Instant.now();
    }

    public Integer getPrediction() { return prediction; }
    public void setPrediction(Integer prediction) { this.prediction = prediction; }

    public Boolean getHasHeartDisease() { return hasHeartDisease; }
    public void setHasHeartDisease(Boolean hasHeartDisease) { this.hasHeartDisease = hasHeartDisease; }

    public Float getRiskProbability() { return riskProbability; }
    public void setRiskProbability(Float riskProbability) { this.riskProbability = riskProbability; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public List<String> getPersonalizedSuggestions() { return personalizedSuggestions; }
    public void setPersonalizedSuggestions(List<String> personalizedSuggestions) { this.personalizedSuggestions = personalizedSuggestions; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}
