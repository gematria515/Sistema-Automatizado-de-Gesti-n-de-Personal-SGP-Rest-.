
package com.sgprest.service;

import com.sgprest.domain.CuentaAcceso;
import com.sgprest.repository.CuentaAccesoRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CuentaAccesoService {

    private final CuentaAccesoRepository cuentaAccesoRepository;

    @Transactional(readOnly = true)
    public Optional<CuentaAcceso> getCuenta(String username) {

        var cuenta = cuentaAccesoRepository.findByUsernameAndActivoTrue(username);

        if (cuenta.isPresent()) {
            var datos = cuenta.get();
            String rol = datos.getPerfil().getNombre();

            // Se verifica el perfil del administrador
            if ("ADMIN".equals(rol) && datos.getEmpleado() == null) {
                return cuenta;
            }

            // Se verifica que el empleado se encuentre activo
            if ("EMPLEADO".equals(rol) && datos.getEmpleado() != null
                    && datos.getEmpleado().isActivo()) {
                return cuenta;
            }
        }

        return Optional.empty();
    }
}
