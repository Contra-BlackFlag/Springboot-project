package com.heartdisease.service.dto;

import java.util.List;

public class ModelInfoResponse {

    private String modelName;
    private String modelType;
    private String engine;
    private List<String> inputFeatures;
    private Integer totalFeatures;
    private String version;

    public ModelInfoResponse() {
    }

    public ModelInfoResponse(String modelName, String modelType, String engine, List<String> inputFeatures, Integer totalFeatures, String version) {
        this.modelName = modelName;
        this.modelType = modelType;
        this.engine = engine;
        this.inputFeatures = inputFeatures;
        this.totalFeatures = totalFeatures;
        this.version = version;
    }

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public String getModelType() { return modelType; }
    public void setModelType(String modelType) { this.modelType = modelType; }

    public String getEngine() { return engine; }
    public void setEngine(String engine) { this.engine = engine; }

    public List<String> getInputFeatures() { return inputFeatures; }
    public void setInputFeatures(List<String> inputFeatures) { this.inputFeatures = inputFeatures; }

    public Integer getTotalFeatures() { return totalFeatures; }
    public void setTotalFeatures(Integer totalFeatures) { this.totalFeatures = totalFeatures; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
}
