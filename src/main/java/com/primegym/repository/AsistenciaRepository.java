package com.primegym.repository;

import com.primegym.entity.Asistencia;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Long> {
    List<Asistencia> findAllByOrderByFechaHoraDesc();
    // RF16: consulta por periodo, con o sin socio.
    List<Asistencia> findByFechaBetweenOrderByFechaHoraDesc(LocalDate desde, LocalDate hasta);
    List<Asistencia> findBySocioIdAndFechaBetweenOrderByFechaHoraDesc(Long socioId, LocalDate desde, LocalDate hasta);
    boolean existsBySocioIdAndFecha(Long socioId, LocalDate fecha);
    long countByFecha(LocalDate fecha);
    long countByFechaBetween(LocalDate desde, LocalDate hasta);

    @Query("select a.fecha, count(a.id) from Asistencia a where a.fecha between :desde and :hasta group by a.fecha order by a.fecha asc")
    List<Object[]> contarPorFechaEntre(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    void deleteBySocioId(Long socioId);
}
