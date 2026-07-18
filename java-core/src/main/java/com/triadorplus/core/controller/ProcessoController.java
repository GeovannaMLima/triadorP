package com.triadorplus.core.controller;

import com.triadorplus.core.dto.DadosLegado;
import com.triadorplus.core.dto.ProcessoRequest;
import com.triadorplus.core.dto.ScoreResponse;
import com.triadorplus.core.model.AuditoriaIA;
import com.triadorplus.core.model.Processo;
import com.triadorplus.core.repository.AuditoriaIARepository;
import com.triadorplus.core.repository.ProcessoRepository;
import com.triadorplus.core.service.LegadoSoapService;
import com.triadorplus.core.service.PrioridadeCalculator;
import com.triadorplus.core.service.ScoreService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/processos")
public class ProcessoController {

    private final ProcessoRepository processoRepository;
    private final AuditoriaIARepository auditoriaIARepository;
    private final ScoreService scoreService;
    private final LegadoSoapService legadoSoapService;
    private final PrioridadeCalculator prioridadeCalculator;

    public ProcessoController(ProcessoRepository processoRepository,
                               AuditoriaIARepository auditoriaIARepository,
                               ScoreService scoreService,
                               LegadoSoapService legadoSoapService,
                               PrioridadeCalculator prioridadeCalculator) {
        this.processoRepository = processoRepository;
        this.auditoriaIARepository = auditoriaIARepository;
        this.scoreService = scoreService;
        this.legadoSoapService = legadoSoapService;
        this.prioridadeCalculator = prioridadeCalculator;
    }

    @PostMapping
    public ResponseEntity<Processo> criar(@RequestBody ProcessoRequest request) {
        Processo processo = Processo.builder()
            .numeroProcesso(request.numeroProcesso())
            .classe(request.classe())
            .vara(request.vara())
            .textoPeticao(request.textoPeticao())
            .build();
        Processo salvo = processoRepository.save(processo);

        ScoreResponse resultado = scoreService.calcularScore(request.textoPeticao());

        AuditoriaIA auditoria = AuditoriaIA.builder()
            .processoId(salvo.getId())
            .scoreSugerido(BigDecimal.valueOf(resultado.score()))
            .justificativa(resultado.justificativa())
            .modeloUsado(resultado.modeloUsado())
            .build();
        auditoriaIARepository.save(auditoria);

        DadosLegado legado = legadoSoapService.consultarProcesso(request.numeroProcesso());

        salvo.setScoreIa(BigDecimal.valueOf(resultado.score()));
        salvo.setPrioridadeLegal(prioridadeCalculator.deveSerPrioritario(resultado.score()));
        salvo.setUnidadeOrigem(legado.unidadeOrigem());
        salvo.setSituacaoLegado(legado.situacaoLegado());
        if (!"N/A".equals(legado.dataProtocoloFisico())) {
            salvo.setDataProtocoloFisico(LocalDate.parse(legado.dataProtocoloFisico()));
        }

        Processo atualizado = processoRepository.save(salvo);

        return ResponseEntity.status(HttpStatus.CREATED).body(atualizado);
    }

    @GetMapping
    public List<Processo> listar() {
        return processoRepository.findAllByOrderByPrioridadeLegalDescScoreIaDesc();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Processo> buscarPorId(@PathVariable UUID id) {
        return processoRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}
