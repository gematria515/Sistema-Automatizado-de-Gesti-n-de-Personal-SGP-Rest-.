package com.sgprest.repository;

import com.sgprest.domain.Empleado;
import com.sgprest.domain.RequisicionUniforme;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RequisicionUniformeRepository extends JpaRepository<RequisicionUniforme, Long> {

    List<RequisicionUniforme> findByEmpleadoOrderByFechaSolicitudDesc(Empleado empleado);

    @Query("SELECT r FROM RequisicionUniforme r WHERE (:estado IS NULL OR :estado = '' OR r.estado = :estado) " +
           "ORDER BY r.fechaSolicitud DESC")
    List<RequisicionUniforme> filtrarPorEstado(@Param("estado") String estado);
}
