package com.primegym.repository;

import com.primegym.entity.Entrenador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntrenadorRepository extends JpaRepository<Entrenador, Long> {
    java.util.List<Entrenador> findByActivoTrueOrderByApellidosAscNombresAsc();
    java.util.Optional<Entrenador> findByCorreoIgnoreCase(String correo);
    long countByActivoTrue();
}
