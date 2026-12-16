package com.sgprest.controller;

import com.sgprest.domain.CuentaAcceso;
import com.sgprest.domain.Empleado;
import com.sgprest.repository.CuentaAccesoRepository;
import com.sgprest.repository.EmpleadoRepository;
import com.sgprest.repository.RequisicionUniformeRepository;
import com.sgprest.repository.UniformeRepository;
import com.sgprest.service.CarritoUniformeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/requisicion")
public class CarritoUniformeController {

    @Autowired
    private UniformeRepository uniformeRepository;

    @Autowired
    private RequisicionUniformeRepository requisicionRepository;

    @Autowired
    private CuentaAccesoRepository cuentaAccesoRepository;

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private CarritoUniformeService carritoService;

    @GetMapping("/listado")
    public String listado(@RequestParam(required = false) String categoria,
                          Authentication authentication,
                          HttpSession session,
                          Model model) {
        Empleado empleado = resolverEmpleadoAutenticado(authentication);

        model.addAttribute("uniformes", uniformeRepository.buscarDisponiblesPorCategoria(categoria));
        model.addAttribute("categoriaSeleccionada", categoria);
        model.addAttribute("carrito", carritoService.obtenerCarrito(session));
        model.addAttribute("totalPrendas", carritoService.calcularTotalPrendas(session));

        if (empleado != null) {
            model.addAttribute("misRequisiciones",
                    requisicionRepository.findByEmpleadoOrderByFechaSolicitudDesc(empleado));
        }
        model.addAttribute("todasRequisiciones", requisicionRepository.filtrarPorEstado(null));

        return "requisicion/listado";
    }

    @PostMapping("/agregar")
    public String agregarAlCarrito(@RequestParam Long idUniforme,
                                   @RequestParam String talla,
                                   @RequestParam(defaultValue = "1") int cantidad,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        try {
            carritoService.agregarItem(session, idUniforme, talla, cantidad);
            redirectAttributes.addFlashAttribute("mensajeExito", "Prenda agregada al carrito.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/requisicion/listado";
    }

    @GetMapping("/eliminar")
    public String eliminarDelCarrito(@RequestParam Long idUniforme,
                                     @RequestParam String talla,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        carritoService.eliminarItem(session, idUniforme, talla);
        redirectAttributes.addFlashAttribute("mensajeExito", "Prenda removida del carrito.");
        return "redirect:/requisicion/listado";
    }

    @GetMapping("/vaciar")
    public String vaciarCarrito(HttpSession session) {
        carritoService.vaciarCarrito(session);
        return "redirect:/requisicion/listado";
    }

    @PostMapping("/confirmar")
    public String confirmarRequisicion(@RequestParam(required = false) String observaciones,
                                       Authentication authentication,
                                       HttpSession session,
                                       RedirectAttributes redirectAttributes) {
        try {
            Empleado empleado = resolverEmpleadoAutenticado(authentication);
            if (empleado == null) {
                throw new IllegalStateException("No se encontró un perfil de empleado vinculado a esta cuenta.");
            }
            carritoService.confirmarRequisicion(session, empleado, observaciones);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Requisición de uniformes registrada correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }
        return "redirect:/requisicion/listado";
    }

    @PostMapping("/estado/{idRequisicion}")
    public String cambiarEstado(@PathVariable Long idRequisicion,
                                @RequestParam String estado,
                                RedirectAttributes redirectAttributes) {
        carritoService.cambiarEstado(idRequisicion, estado);
        redirectAttributes.addFlashAttribute("mensajeExito", "Estado de requisición actualizado a " + estado);
        return "redirect:/requisicion/listado";
    }

   private Empleado resolverEmpleadoAutenticado(Authentication auth) {
        if (auth == null) return null;
        CuentaAcceso cuenta = cuentaAccesoRepository.findByUsernameAndActivoTrue(auth.getName()).orElse(null);
        if (cuenta != null && cuenta.getEmpleado() != null) {
            return cuenta.getEmpleado();
        }
        // Fallback si no hay relación directa en CuentaAcceso: toma el primer empleado registrado
        return empleadoRepository.findAll().stream().findFirst().orElse(null);
    }
}
