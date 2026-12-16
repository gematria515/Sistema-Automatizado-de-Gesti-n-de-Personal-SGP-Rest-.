package com.sgprest.repository;

import com.sgprest.domain.Uniforme;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UniformeRepository extends JpaRepository<Uniforme, Long> {

    List<Uniforme> findByActivoTrueAndStockGreaterThan(int stock);

    @Query("SELECT u FROM Uniforme u WHERE u.activo = true AND u.stock > 0 " +
           "AND (:categoria IS NULL OR :categoria = '' OR u.categoria = :categoria)")
    List<Uniforme> buscarDisponiblesPorCategoria(@Param("categoria") String categoria);
}
