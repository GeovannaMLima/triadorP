package com.triadorplus.core.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "auditoria_ia")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class AuditoriaIA {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "processo_id", nullable = false)
    private UUID processoId;

    @Column(name = "score_sugerido", nullable = false)
    private BigDecimal scoreSugerido;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String justificativa;

    @Column(name = "modelo_usado", nullable = false)
    private String modeloUsado;

    @Column(name = "criado_em")
    private LocalDateTime criadoEm;

    @PrePersist
    public void prePersist() {
        if (criadoEm == null) criadoEm = LocalDateTime.now();
    }
}
