package com.sgprest.service;

import com.sgprest.domain.*;
import com.sgprest.repository.RequisicionUniformeRepository;
import com.sgprest.repository.UniformeRepository;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarritoUniformeService {

    private static final String SESSION_KEY = "carritoUniformes";

    @Autowired
    private UniformeRepository uniformeRepository;

    @Autowired
    private RequisicionUniformeRepository requisicionRepository;

    @SuppressWarnings("unchecked")
    public List<ItemCarritoUniforme> obtenerCarrito(HttpSession session) {
        List<ItemCarritoUniforme> carrito = (List<ItemCarritoUniforme>) session.getAttribute(SESSION_KEY);
        if (carrito == null) {
            carrito = new ArrayList<>();
            session.setAttribute(SESSION_KEY, carrito);
        }
        return carrito;
    }

    public void agregarItem(HttpSession session, Long idUniforme, String talla, int cantidad) {
        if (cantidad <= 0) return;

        Uniforme uniforme = uniformeRepository.findById(idUniforme)
                .orElseThrow(() -> new IllegalArgumentException("Prenda no encontrada"));

        List<ItemCarritoUniforme> carrito = obtenerCarrito(session);

        // Calcular cuántas unidades de este uniforme ya están en el carrito (sumando tallas)
        int yaEnCarrito = carrito.stream()
                .filter(i -> i.getUniforme().getIdUniforme().equals(idUniforme))
                .mapToInt(ItemCarritoUniforme::getCantidad)
                .sum();

        if (yaEnCarrito + cantidad > uniforme.getStock()) {
            throw new IllegalStateException("Stock insuficiente para " + uniforme.getNombre()
                    + ". Disponible: " + (uniforme.getStock() - yaEnCarrito));
        }

        // Si ya existe la misma prenda con la misma talla, sumar cantidad
        for (ItemCarritoUniforme item : carrito) {
            if (item.getUniforme().getIdUniforme().equals(idUniforme)
                    && item.getTalla().equalsIgnoreCase(talla)) {
                item.setCantidad(item.getCantidad() + cantidad);
                session.setAttribute(SESSION_KEY, carrito);
                return;
            }
        }

        carrito.add(new ItemCarritoUniforme(uniforme, talla, cantidad));
        session.setAttribute(SESSION_KEY, carrito);
    }

    public void eliminarItem(HttpSession session, Long idUniforme, String talla) {
        List<ItemCarritoUniforme> carrito = obtenerCarrito(session);
        carrito.removeIf(i -> i.getUniforme().getIdUniforme().equals(idUniforme)
                && i.getTalla().equalsIgnoreCase(talla));
        session.setAttribute(SESSION_KEY, carrito);
    }

    public void vaciarCarrito(HttpSession session) {
        session.removeAttribute(SESSION_KEY);
    }

    public int calcularTotalPrendas(HttpSession session) {
        return obtenerCarrito(session).stream()
                .mapToInt(ItemCarritoUniforme::getCantidad)
                .sum();
    }

    @Transactional
    public RequisicionUniforme confirmarRequisicion(HttpSession session, Empleado empleado, String observaciones) {
        List<ItemCarritoUniforme> carrito = obtenerCarrito(session);
        if (carrito.isEmpty()) {
            throw new IllegalStateException("El carrito de uniformes está vacío.");
        }

        RequisicionUniforme requisicion = new RequisicionUniforme();
        requisicion.setEmpleado(empleado);
        requisicion.setFechaSolicitud(LocalDateTime.now());
        requisicion.setEstado("PENDIENTE");
        requisicion.setObservaciones(observaciones);

        int totalPrendas = 0;

        for (ItemCarritoUniforme item : carrito) {
            Uniforme uniformeBD = uniformeRepository.findById(item.getUniforme().getIdUniforme())
                    .orElseThrow(() -> new IllegalArgumentException("Uniforme no encontrado"));

            if (uniformeBD.getStock() < item.getCantidad()) {
                throw new IllegalStateException("Stock insuficiente al confirmar: " + uniformeBD.getNombre());
            }

            // Descontar inventario
            uniformeBD.setStock(uniformeBD.getStock() - item.getCantidad());
            uniformeRepository.save(uniformeBD);

            RequisicionDetalle detalle = new RequisicionDetalle();
            detalle.setRequisicion(requisicion);
            detalle.setUniforme(uniformeBD);
            detalle.setTalla(item.getTalla());
            detalle.setCantidad(item.getCantidad());

            requisicion.getDetalles().add(detalle);
            totalPrendas += item.getCantidad();
        }

        requisicion.setTotalPrendas(totalPrendas);
        RequisicionUniforme guardada = requisicionRepository.save(requisicion);

        vaciarCarrito(session);
        return guardada;
    }

    @Transactional
    public void cambiarEstado(Long idRequisicion, String nuevoEstado) {
        RequisicionUniforme req = requisicionRepository.findById(idRequisicion)
                .orElseThrow(() -> new IllegalArgumentException("Requisición no encontrada"));

        // Si se rechaza una orden pendiente, devolver el stock al catálogo
        if ("RECHAZADA".equalsIgnoreCase(nuevoEstado) && !"RECHAZADA".equalsIgnoreCase(req.getEstado())) {
            for (RequisicionDetalle det : req.getDetalles()) {
                Uniforme u = det.getUniforme();
                u.setStock(u.getStock() + det.getCantidad());
                uniformeRepository.save(u);
            }
        }
        req.setEstado(nuevoEstado);
        requisicionRepository.save(req);
    }
}
