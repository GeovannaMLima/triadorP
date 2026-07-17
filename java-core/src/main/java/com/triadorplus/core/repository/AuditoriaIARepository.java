package com.triadorplus.core.repository;

import com.triadorplus.core.model.AuditoriaIA;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface AuditoriaIARepository extends JpaRepository<AuditoriaIA, UUID> {
}
