package com.primegym.repository;

import com.primegym.entity.RegistroProgreso;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroProgresoRepository extends JpaRepository<RegistroProgreso, Long> {
    List<RegistroProgreso> findBySocioIdOrderByFechaRegistroAscIdAsc(Long socioId);
    List<RegistroProgreso> findBySocioIdOrderByFechaRegistroDescIdDesc(Long socioId);
    boolean existsBySocioIdAndFechaRegistroAndTipoControl(Long socioId, LocalDate fechaRegistro, String tipoControl);
    void deleteBySocioId(Long socioId);
}
