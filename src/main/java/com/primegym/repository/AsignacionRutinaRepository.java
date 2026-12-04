package com.primegym.repository;

import com.primegym.entity.AsignacionRutina;
import com.primegym.entity.Socio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AsignacionRutinaRepository extends JpaRepository<AsignacionRutina, Long> {
    List<AsignacionRutina> findBySocioIdAndActivoTrueOrderByFechaAsignacionDesc(Long socioId);
    boolean existsByRutinaIdAndSocioIdAndActivoTrue(Long rutinaId, Long socioId);

    // RF05: socios con una rutina activa de este entrenador (los unicos que el entrenador puede consultar).
    @Query("select distinct a.socio from AsignacionRutina a where a.rutina.entrenador.id = :entrenadorId and a.activo = true order by a.socio.apellidos, a.socio.nombres")
    List<Socio> sociosAsignadosAlEntrenador(@Param("entrenadorId") Long entrenadorId);

    void deleteBySocioId(Long socioId);
}
