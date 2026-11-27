package com.primegym.repository;

import com.primegym.entity.Rutina;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RutinaRepository extends JpaRepository<Rutina, Long> {
    java.util.List<Rutina> findByEntrenadorIdOrderByFechaCreacionDesc(Long entrenadorId);
    java.util.List<Rutina> findAllByOrderByFechaCreacionDesc();
    java.util.Optional<Rutina> findByEntrenadorIdAndNombreIgnoreCase(Long entrenadorId, String nombre);
}
