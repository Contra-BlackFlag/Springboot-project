package com.heartdisease.service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class HeartDiseasePredictionRequest {

    @NotNull(message = "Patient ID is required")
    private Double id;

    @NotNull(message = "Age is required")
    @Min(value = 1, message = "Age must be at least 1")
    @Max(value = 120, message = "Age must be at most 120")
    private Double age;

    @NotNull(message = "Gender is required (1: Female, 2: Male)")
    @Min(value = 1, message = "Gender must be 1 or 2")
    @Max(value = 2, message = "Gender must be 1 or 2")
    private Integer gender;

    @NotNull(message = "Height is required (in cm)")
    @Min(value = 50, message = "Height must be at least 50 cm")
    @Max(value = 250, message = "Height must be at most 250 cm")
    private Double height;

    @NotNull(message = "Weight is required (in kg)")
    @Min(value = 20, message = "Weight must be at least 20 kg")
    @Max(value = 300, message = "Weight must be at most 300 kg")
    private Double weight;

    @NotNull(message = "Systolic blood pressure (ap_hi) is required")
    @JsonProperty("ap_hi")
    private Double apHi;

    @NotNull(message = "Diastolic blood pressure (ap_lo) is required")
    @JsonProperty("ap_lo")
    private Double apLo;

    @NotNull(message = "Cholesterol level is required (1: Normal, 2: Above Normal, 3: Well Above Normal)")
    @Min(value = 1, message = "Cholesterol must be 1, 2, or 3")
    @Max(value = 3, message = "Cholesterol must be 1, 2, or 3")
    private Integer cholesterol;

    @NotNull(message = "Glucose level is required (1: Normal, 2: Above Normal, 3: Well Above Normal)")
    @Min(value = 1, message = "Glucose must be 1, 2, or 3")
    @Max(value = 3, message = "Glucose must be 1, 2, or 3")
    private Integer gluc;

    @NotNull(message = "Smoking status is required (0: No, 1: Yes)")
    @Min(value = 0, message = "Smoke must be 0 or 1")
    @Max(value = 1, message = "Smoke must be 0 or 1")
    private Integer smoke;

    @NotNull(message = "Alcohol intake status is required (0: No, 1: Yes)")
    @Min(value = 0, message = "Alco must be 0 or 1")
    @Max(value = 1, message = "Alco must be 0 or 1")
    private Integer alco;

    @NotNull(message = "Physical activity status is required (0: No, 1: Yes)")
    @Min(value = 0, message = "Active must be 0 or 1")
    @Max(value = 1, message = "Active must be 0 or 1")
    private Integer active;

    @NotNull(message = "BMI is required")
    @Min(value = 10, message = "BMI must be at least 10")
    @Max(value = 80, message = "BMI must be at most 80")
    private Double bmi;

    public HeartDiseasePredictionRequest() {
    }

    public HeartDiseasePredictionRequest(Double id, Double age, Integer gender, Double height, Double weight, 
                                        Double apHi, Double apLo, Integer cholesterol, Integer gluc, 
                                        Integer smoke, Integer alco, Integer active, Double bmi) {
        this.id = id;
        this.age = age;
        this.gender = gender;
        this.height = height;
        this.weight = weight;
        this.apHi = apHi;
        this.apLo = apLo;
        this.cholesterol = cholesterol;
        this.gluc = gluc;
        this.smoke = smoke;
        this.alco = alco;
        this.active = active;
        this.bmi = bmi;
    }

    public Double getId() { return id; }
    public void setId(Double id) { this.id = id; }

    public Double getAge() { return age; }
    public void setAge(Double age) { this.age = age; }

    public Integer getGender() { return gender; }
    public void setGender(Integer gender) { this.gender = gender; }

    public Double getHeight() { return height; }
    public void setHeight(Double height) { this.height = height; }

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public Double getApHi() { return apHi; }
    public void setApHi(Double apHi) { this.apHi = apHi; }

    public Double getApLo() { return apLo; }
    public void setApLo(Double apLo) { this.apLo = apLo; }

    public Integer getCholesterol() { return cholesterol; }
    public void setCholesterol(Integer cholesterol) { this.cholesterol = cholesterol; }

    public Integer getGluc() { return gluc; }
    public void setGluc(Integer gluc) { this.gluc = gluc; }

    public Integer getSmoke() { return smoke; }
    public void setSmoke(Integer smoke) { this.smoke = smoke; }

    public Integer getAlco() { return alco; }
    public void setAlco(Integer alco) { this.alco = alco; }

    public Integer getActive() { return active; }
    public void setActive(Integer active) { this.active = active; }

    public Double getBmi() { return bmi; }
    public void setBmi(Double bmi) { this.bmi = bmi; }

    /**
     * Converts the request fields into an array of 13 float features matching model input order:
     * ["id", "age", "gender", "height", "weight", "ap_hi", "ap_lo", "cholesterol", "gluc", "smoke", "alco", "active", "bmi"]
     */
    public float[] toFeatureArray() {
        return new float[] {
            id.floatValue(),
            age.floatValue(),
            gender.floatValue(),
            height.floatValue(),
            weight.floatValue(),
            apHi.floatValue(),
            apLo.floatValue(),
            cholesterol.floatValue(),
            gluc.floatValue(),
            smoke.floatValue(),
            alco.floatValue(),
            active.floatValue(),
            bmi.floatValue()
        };
    }
}
