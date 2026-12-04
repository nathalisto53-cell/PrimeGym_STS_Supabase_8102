package com.primegym.repository;

import com.primegym.entity.Membresia;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MembresiaRepository extends JpaRepository<Membresia, Long> {
    List<Membresia> findBySocioIdOrderByFechaInicioDesc(Long socioId);
    List<Membresia> findAllByOrderByFechaInicioDesc();
    long countByEstadoAndFechaInicioLessThanEqualAndFechaVencimientoGreaterThanEqual(String estado, LocalDate desde, LocalDate hasta);
    long countByEstadoAndFechaVencimientoBefore(String estado, LocalDate fecha);
    long countByEstadoAndFechaVencimientoBetween(String estado, LocalDate desde, LocalDate hasta);
    long countByEstado(String estado);

    @Query("select m.plan.nombre, count(m.id) from Membresia m where m.fechaInicio between :desde and :hasta group by m.plan.nombre order by count(m.id) desc")
    List<Object[]> contarPorPlanEnPeriodo(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("select count(m) > 0 from Membresia m where m.socio.id = :socioId and m.estado = 'ACTIVA' "
        + "and m.fechaInicio <= :fin and m.fechaVencimiento >= :inicio")
    boolean existsSolapamientoActivo(@Param("socioId") Long socioId, @Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    @Query("select count(m) > 0 from Membresia m where m.socio.id = :socioId and m.id <> :id and m.estado = 'ACTIVA' "
        + "and m.fechaInicio <= :fin and m.fechaVencimiento >= :inicio")
    boolean existsSolapamientoActivoExcluyendo(@Param("socioId") Long socioId, @Param("inicio") LocalDate inicio,
        @Param("fin") LocalDate fin, @Param("id") Long id);

    void deleteBySocioId(Long socioId);
}
