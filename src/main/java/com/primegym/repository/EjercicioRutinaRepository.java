package com.primegym.repository;

import com.primegym.entity.EjercicioRutina;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EjercicioRutinaRepository extends JpaRepository<EjercicioRutina, Long> {
    java.util.List<EjercicioRutina> findByRutinaId(Long rutinaId);
    boolean existsByRutinaIdAndNombreEjercicioIgnoreCase(Long rutinaId, String nombreEjercicio);
}
