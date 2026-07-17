package com.triadorplus.core.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ScoreResponse(
    double score,
    String justificativa,
    @JsonProperty("modelo_usado") String modeloUsado
) {}
