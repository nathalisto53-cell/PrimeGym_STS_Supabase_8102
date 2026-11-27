package com.primegym.repository;

import com.primegym.entity.EjercicioCatalogo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EjercicioCatalogoRepository extends JpaRepository<EjercicioCatalogo, Long> {
    List<EjercicioCatalogo> findByActivoTrueOrderByGrupoMuscularAscNombreAsc();
    Optional<EjercicioCatalogo> findByNombreIgnoreCase(String nombre);
}
