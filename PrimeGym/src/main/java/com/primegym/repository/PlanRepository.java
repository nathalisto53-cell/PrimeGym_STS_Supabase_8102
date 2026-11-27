package com.primegym.repository;

import com.primegym.entity.Plan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanRepository extends JpaRepository<Plan, Long> {
    java.util.List<Plan> findByActivoTrueOrderByNombreAsc();
    java.util.Optional<Plan> findByNombreIgnoreCase(String nombre);
    long countByActivoFalse();
}
