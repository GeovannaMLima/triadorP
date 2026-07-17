package com.triadorplus.core.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.triadorplus.core.dto.ScoreResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.util.Map;

@Service
public class ScoreService {

    private static final Logger log = LoggerFactory.getLogger(ScoreService.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public ScoreService(@Value("${python.ai.url}") String pythonAiUrl) {
        HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .build();

        this.restClient = RestClient.builder()
            .baseUrl(pythonAiUrl)
            .requestFactory(new JdkClientHttpRequestFactory(httpClient))
            .build();

        this.objectMapper = new ObjectMapper();
    }

    public ScoreResponse calcularScore(String textoPeticao) {
        try {
            String jsonBody = objectMapper.writeValueAsString(Map.of("texto_peticao", textoPeticao));

            log.info("Chamando servico de IA com payload: {}", jsonBody);

            ScoreResponse resultado = restClient.post()
                .uri("/score")
                .contentType(MediaType.APPLICATION_JSON)
                .body(jsonBody)
                .retrieve()
                .body(ScoreResponse.class);

            log.info("Resposta do servico de IA: {}", resultado);
            return resultado;
        } catch (Exception e) {
            log.warn("Falha ao chamar servico de IA: {}. Usando score neutro de contingencia.", e.getMessage());
            return new ScoreResponse(0.0, "Servico de IA indisponivel no momento da triagem.", "indisponivel");
        }
    }
}
