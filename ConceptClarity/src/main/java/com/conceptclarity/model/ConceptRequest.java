package com.conceptclarity.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ConceptRequest {

    @NotBlank(message = "Concept/question cannot be empty")
    private String concept;

    @NotNull(message = "Explanation level is required")
    private Level level;

    @NotNull(message = "Explanation type is required")
    private ExplanationType type;

    public enum Level {
        BEGINNER, INTERMEDIATE, ADVANCED
    }

    public enum ExplanationType {
        DEFINITION, DETAILED, STEP_BY_STEP
    }

    public String getConcept() { return concept; }
    public void setConcept(String concept) { this.concept = concept; }

    public Level getLevel() { return level; }
    public void setLevel(Level level) { this.level = level; }

    public ExplanationType getType() { return type; }
    public void setType(ExplanationType type) { this.type = type; }
}
