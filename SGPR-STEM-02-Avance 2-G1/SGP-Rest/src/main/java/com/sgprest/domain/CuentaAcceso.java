
package com.sgprest.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "cuenta_acceso")
public class CuentaAcceso implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 75)
    private String username;

    @Column(nullable = false, length = 512)
    private String password;

    private boolean activo;

    // Relación con la clase PerfilAcceso
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "perfil_id", nullable = false)
    private PerfilAcceso perfil;

    // Relación con la clase Empleado
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "empleado_id", unique = true)
    private Empleado empleado;
}
