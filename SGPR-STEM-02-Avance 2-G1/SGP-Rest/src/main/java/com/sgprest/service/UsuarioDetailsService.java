
package com.sgprest.service;

import com.sgprest.domain.CuentaAcceso;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("userDetailsService")
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService {

    private final CuentaAccesoService cuentaAccesoService;

    // Se busca la cuenta del usuario al iniciar sesion
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        CuentaAcceso cuenta = cuentaAccesoService.getCuenta(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuario no encontrado: " + username));

        // Se retorna el usuario con su password y rol
        return User.builder()
                .username(cuenta.getUsername())
                .password(cuenta.getPassword())
                .roles(cuenta.getPerfil().getNombre())
                .build();
    }
}
