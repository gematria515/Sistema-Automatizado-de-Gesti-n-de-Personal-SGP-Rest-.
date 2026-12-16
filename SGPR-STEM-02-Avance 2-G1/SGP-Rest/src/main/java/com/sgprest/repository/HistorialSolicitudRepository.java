package com.sgprest.repository;

import com.sgprest.domain.HistorialSolicitud;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistorialSolicitudRepository
        extends JpaRepository<HistorialSolicitud, Long> {

    List<HistorialSolicitud> findAllByOrderByFechaCambioDescIdDesc();
}