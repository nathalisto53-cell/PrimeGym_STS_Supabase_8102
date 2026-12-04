package com.primegym.repository;

import com.primegym.entity.RendimientoEjercicio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RendimientoEjercicioRepository extends JpaRepository<RendimientoEjercicio, Long> {
    List<RendimientoEjercicio> findBySesionIdOrderByIdAsc(Long sesionId);
    List<RendimientoEjercicio> findBySesionSocioIdOrderBySesionFechaRealizacionDescIdDesc(Long socioId);
    void deleteBySesionSocioId(Long socioId);
}
