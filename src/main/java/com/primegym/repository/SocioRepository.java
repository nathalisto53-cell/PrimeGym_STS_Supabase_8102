package com.primegym.repository;

import com.primegym.entity.Socio;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SocioRepository extends JpaRepository<Socio, Long> {
    boolean existsByNumeroDocumento(String numeroDocumento);
    Optional<Socio> findByNumeroDocumento(String numeroDocumento);
    List<Socio> findByActivoTrueOrderByApellidosAscNombresAsc();
    long countByActivoTrue();
    long countByActivoFalse();
    long countByFechaRegistroBetween(LocalDate desde, LocalDate hasta);

    @Query("select s.fechaRegistro from Socio s where s.fechaRegistro between :desde and :hasta")
    List<LocalDate> fechasRegistroEntre(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("select count(s) from Socio s where s.activo = true and not exists ("
        + "select 1 from Membresia m where m.socio.id = s.id and m.estado = 'ACTIVA' "
        + "and m.fechaInicio <= :hoy and m.fechaVencimiento >= :hoy)")
    long countSociosActivosSinMembresiaVigente(@Param("hoy") LocalDate hoy);

    @Query("select s from Socio s where lower(s.nombres) like lower(concat('%', :q, '%')) "
        + "or lower(s.apellidos) like lower(concat('%', :q, '%')) "
        + "or lower(s.numeroDocumento) like lower(concat('%', :q, '%')) "
        + "order by s.apellidos asc, s.nombres asc")
    List<Socio> buscarPorTexto(@Param("q") String q);
}
