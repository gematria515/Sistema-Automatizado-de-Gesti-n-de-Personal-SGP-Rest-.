package com.sgprest.service;

import com.sgprest.domain.HistorialSolicitud;
import com.sgprest.domain.Solicitud;
import com.sgprest.repository.EmpleadoRepository;
import com.sgprest.repository.HistorialSolicitudRepository;
import com.sgprest.repository.SolicitudRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SolicitudService {

    private final SolicitudRepository solicitudRepository;
    private final EmpleadoRepository empleadoRepository;
    private final HistorialSolicitudRepository historialSolicitudRepository;
    private final CuentaAccesoService cuentaAccesoService;

    @Transactional(readOnly = true)
    public List<Solicitud> getSolicitudes(Long idEmpleado, boolean admin) {
        if (admin) {
            return solicitudRepository.findAll();
        }
        if (idEmpleado == null) {
            return new ArrayList<>();
        }
        return solicitudRepository.findByEmpleadoIdOrderByIdDesc(idEmpleado);
    }

    @Transactional
    public void save(Solicitud solicitud, Long idEmpleado) {
        if (!"VACACIONES".equals(solicitud.getTipo())
                && !"CAMBIO_TURNO".equals(solicitud.getTipo())) {
            throw new IllegalArgumentException("solicitud.error01");
        }

        if (solicitud.getFechaInicio() == null
                || solicitud.getFechaFin() == null
                || solicitud.getFechaFin().isBefore(solicitud.getFechaInicio())) {
            throw new IllegalArgumentException("solicitud.error02");
        }

        solicitud.setId(null);
        solicitud.setEmpleado(empleadoRepository.findById(idEmpleado).get());
        solicitud.setEstado("PENDIENTE");
        solicitudRepository.save(solicitud);
    }

    @Transactional
    public void decidir(Long idSolicitud, String decision, String username) {
        if (!"aprobar".equals(decision) && !"rechazar".equals(decision)) {
            throw new IllegalArgumentException("solicitud.error04");
        }

        var cuenta = cuentaAccesoService.getCuenta(username)
                .filter(c -> "ADMIN".equals(c.getPerfil().getNombre()))
                .orElseThrow(() -> new IllegalStateException("error.recurso.acceso"));

        Solicitud solicitud = solicitudRepository.buscarParaDecidir(idSolicitud)
                .orElseThrow(() -> new IllegalArgumentException("solicitud.error05"));

        String estadoAnterior = solicitud.getEstado();
        if (!"PENDIENTE".equals(estadoAnterior)) {
            throw new IllegalStateException("solicitud.error03");
        }

        String estadoNuevo = "aprobar".equals(decision) ? "APROBADA" : "RECHAZADA";
        solicitud.setEstado(estadoNuevo);
        solicitudRepository.save(solicitud);

        HistorialSolicitud historial = new HistorialSolicitud();
        historial.setSolicitud(solicitud);
        historial.setCuentaAcceso(cuenta);
        historial.setEstadoAnterior(estadoAnterior);
        historial.setEstadoNuevo(estadoNuevo);
        historial.setFechaCambio(LocalDateTime.now());
        historialSolicitudRepository.save(historial);
    }

    @Transactional(readOnly = true)
    public Map<Long, List<HistorialSolicitud>> getHistorialPorSolicitud() {
        return historialSolicitudRepository.findAllByOrderByFechaCambioDescIdDesc()
                .stream()
                .collect(Collectors.groupingBy(h -> h.getSolicitud().getId()));
    }
    
}