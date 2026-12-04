package com.primegym.repository;

import com.primegym.entity.Rol;
import com.primegym.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    java.util.Optional<Usuario> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsBySocioId(Long socioId);
    boolean existsBySocioIdAndIdNot(Long socioId, Long id);
    boolean existsByEntrenadorId(Long entrenadorId);
    boolean existsByEntrenadorIdAndIdNot(Long entrenadorId, Long id);
    long countByRol(Rol rol);
    void deleteBySocioId(Long socioId);
}
