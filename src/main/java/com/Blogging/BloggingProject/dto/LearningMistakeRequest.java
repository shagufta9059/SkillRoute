package com.Blogging.BloggingProject.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LearningMistakeRequest {

    @NotBlank(message = "Concept is required")
    @Size(max = 150)
    private String concept;

    @NotBlank(message = "Mistake is required")
    @Size(max = 3000)
    private String mistake;

    @NotBlank(message = "Correction is required")
    @Size(max = 3000)
    private String correction;

    public String getConcept() {
        return concept;
    }

    public void setConcept(String concept) {
        this.concept = concept;
    }

    public String getMistake() {
        return mistake;
    }

    public void setMistake(String mistake) {
        this.mistake = mistake;
    }

    public String getCorrection() {
        return correction;
    }

    public void setCorrection(String correction) {
        this.correction = correction;
    }
}