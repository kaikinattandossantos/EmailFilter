package com.example.AWS_Pipelinas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.AWS_Pipelinas.model.Rule;

public interface RuleRepository extends JpaRepository<Rule, Long> {
}