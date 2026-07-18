package com.triadorplus.core.service;

import org.springframework.stereotype.Component;

@Component
public class PrioridadeCalculator {

    private static final double LIMITE_PRIORIDADE = 70.0;

    public boolean deveSerPrioritario(double score) {
        return score >= LIMITE_PRIORIDADE;
    }
}
