package com.conceptclarity.model;

public class ConceptResponse {

    private String concept;
    private String level;
    private String type;
    private String explanation;

    public ConceptResponse(String concept, String level, String type, String explanation) {
        this.concept = concept;
        this.level = level;
        this.type = type;
        this.explanation = explanation;
    }

    public String getConcept() { return concept; }
    public String getLevel() { return level; }
    public String getType() { return type; }
    public String getExplanation() { return explanation; }
}
