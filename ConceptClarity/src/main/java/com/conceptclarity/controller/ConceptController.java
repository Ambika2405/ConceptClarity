package com.conceptclarity.controller;

import com.conceptclarity.model.ConceptRequest;
import com.conceptclarity.model.ConceptResponse;
import com.conceptclarity.service.ConceptService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/concepts")
@CrossOrigin(origins = "*")
public class ConceptController {

    private final ConceptService conceptService;

    public ConceptController(ConceptService conceptService) {
        this.conceptService = conceptService;
    }

    @PostMapping("/explain")
    public ResponseEntity<?> explainConcept(@Valid @RequestBody ConceptRequest request) {
        try {
            ConceptResponse response = conceptService.explain(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
}
