package com.primegym.repository;

import com.primegym.entity.ObjetivoFisico;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ObjetivoFisicoRepository extends JpaRepository<ObjetivoFisico, Long> {
    Optional<ObjetivoFisico> findFirstBySocioIdAndEstadoOrderByFechaInicioDescIdDesc(Long socioId, String estado);
    List<ObjetivoFisico> findBySocioIdOrderByFechaInicioDescIdDesc(Long socioId);
    void deleteBySocioId(Long socioId);
}
