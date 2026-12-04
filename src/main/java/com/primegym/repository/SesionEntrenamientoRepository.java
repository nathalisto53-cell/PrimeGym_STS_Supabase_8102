package com.primegym.repository;

import com.primegym.entity.SesionEntrenamiento;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SesionEntrenamientoRepository extends JpaRepository<SesionEntrenamiento, Long> {
    List<SesionEntrenamiento> findBySocioIdOrderByFechaRealizacionDescIdDesc(Long socioId);
    long countBySocioIdAndEstadoAndFechaRealizacionBetween(Long socioId, String estado, LocalDate desde, LocalDate hasta);
    long countBySocioIdAndEstado(Long socioId, String estado);
    boolean existsBySocioIdAndAsignacionRutinaIdAndFechaRealizacion(Long socioId, Long asignacionRutinaId, LocalDate fechaRealizacion);
    void deleteBySocioId(Long socioId);
}
