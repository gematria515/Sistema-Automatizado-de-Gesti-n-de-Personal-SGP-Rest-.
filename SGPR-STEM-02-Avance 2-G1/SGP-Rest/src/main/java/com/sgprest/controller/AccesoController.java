
package com.sgprest.controller;

import com.sgprest.service.CuentaAccesoService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
public class AccesoController {

    private final CuentaAccesoService cuentaAccesoService;

    @GetMapping("/")
    public String inicio(HttpSession session) {

        // Se obtiene el usuario autenticado
        var auth = SecurityContextHolder.getContext().getAuthentication();

        var cuenta = cuentaAccesoService.getCuenta(auth.getName())
                .orElse(null);

        // Se verifica que la cuenta y el rol sean validos
        if (cuenta == null || auth.getAuthorities().stream().noneMatch(
                permiso -> permiso.getAuthority().equals(
                        "ROLE_" + cuenta.getPerfil().getNombre()))) {

            SecurityContextHolder.clearContext();
            session.invalidate();

            return "redirect:/login?error=true";
        }

        // Se guarda el rol del usuario en la sesion
        session.setAttribute("rol", cuenta.getPerfil().getNombre());

        if (cuenta.getEmpleado() != null) {
            session.setAttribute("usuario", cuenta.getEmpleado().getNombre());
            session.setAttribute("empleadoId", cuenta.getEmpleado().getId());
        } else {
            session.setAttribute("usuario", "Administrador");
            session.removeAttribute("empleadoId");
        }

        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @RequestMapping("/acceso_denegado")
    public String accesoDenegado() {
        return "acceso_denegado";
    }
}
