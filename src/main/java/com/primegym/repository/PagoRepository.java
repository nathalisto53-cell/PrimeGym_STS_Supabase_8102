package com.primegym.repository;

import com.primegym.entity.Pago;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PagoRepository extends JpaRepository<Pago, Long> {
    List<Pago> findAllByOrderByFechaPagoDescIdDesc();
    List<Pago> findBySocioIdOrderByFechaPagoDesc(Long socioId);
    List<Pago> findByFechaPagoBetweenOrderByFechaPagoDescIdDesc(LocalDate desde, LocalDate hasta);
    List<Pago> findBySocioIdAndFechaPagoBetweenOrderByFechaPagoDescIdDesc(Long socioId, LocalDate desde, LocalDate hasta);
    long countByFechaPagoBetween(LocalDate desde, LocalDate hasta);

    @Query("select coalesce(sum(p.importe), 0) from Pago p where p.fechaPago between :desde and :hasta")
    BigDecimal sumarImporteEntre(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("select p.fechaPago, p.importe from Pago p where p.fechaPago between :desde and :hasta order by p.fechaPago asc")
    List<Object[]> pagosEntre(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    void deleteBySocioId(Long socioId);
}
