package com.example.AWS_Pipelinas.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data // Anotação do Lombok
public class Rule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String conditionType; // Ex: "SUBJECT_CONTAINS"
    private String conditionValue; // Ex: "Promoção"
    private String actionType; // Ex: "MARK_AS_READ", "LOG"
}