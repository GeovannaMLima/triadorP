package com.triadorplus.core.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "processos")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Processo {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "numero_processo", unique = true, nullable = false)
    private String numeroProcesso;

    private String classe;
    private String vara;

    @Column(name = "texto_peticao", nullable = false, columnDefinition = "TEXT")
    private String textoPeticao;

    @Column(name = "data_distribuicao")
    private LocalDate dataDistribuicao;

    @Builder.Default
    private String status = "AGUARDANDO_TRIAGEM";

    @Column(name = "prioridade_legal")
    @Builder.Default
    private boolean prioridadeLegal = false;

    @Column(name = "score_ia")
    private BigDecimal scoreIa;

    @Column(name = "unidade_origem")
    private String unidadeOrigem;

    @Column(name = "data_protocolo_fisico")
    private LocalDate dataProtocoloFisico;

    @Column(name = "situacao_legado")
    private String situacaoLegado;

    @Column(name = "criado_em")
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        criadoEm = now;
        atualizadoEm = now;
        if (dataDistribuicao == null) dataDistribuicao = LocalDate.now();
    }

    @PreUpdate
    public void preUpdate() {
        atualizadoEm = LocalDateTime.now();
    }
}
