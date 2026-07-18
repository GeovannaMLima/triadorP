package com.triadorplus.core.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class PrioridadeCalculatorTest {

    private final PrioridadeCalculator calculator = new PrioridadeCalculator();

    @Test
    void deveSerPrioritarioQuandoScoreForExatamente70() {
        assertThat(calculator.deveSerPrioritario(70.0)).isTrue();
    }

    @Test
    void naoDeveSerPrioritarioQuandoScoreForMenorQue70() {
        assertThat(calculator.deveSerPrioritario(69.9)).isFalse();
    }

    @ParameterizedTest
    @CsvSource({
        "100.0, true",
        "85.5, true",
        "50.0, false",
        "0.0, false"
    })
    void deveCalcularPrioridadeCorretamenteParaVariosScores(double score, boolean esperado) {
        assertThat(calculator.deveSerPrioritario(score)).isEqualTo(esperado);
    }
}
