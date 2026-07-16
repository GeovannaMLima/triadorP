package com.triadorplus.core.repository;

import com.triadorplus.core.model.Processo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ProcessoRepository extends JpaRepository<Processo, UUID> {
    List<Processo> findAllByOrderByPrioridadeLegalDescScoreIaDesc();
}
