package com.triadorplus.core.controller;

import com.triadorplus.core.dto.ProcessoRequest;
import com.triadorplus.core.model.Processo;
import com.triadorplus.core.repository.ProcessoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/processos")
public class ProcessoController {

    private final ProcessoRepository processoRepository;

    public ProcessoController(ProcessoRepository processoRepository) {
        this.processoRepository = processoRepository;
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
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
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
