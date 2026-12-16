package com.sgprest.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import lombok.Data;

@Data
@Entity
@Table(name = "uniforme")
public class Uniforme implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_uniforme")
    private Long idUniforme;

    private String nombre;
    private String descripcion;
    private String categoria;

    @Column(name = "tallas_disponibles")
    private String tallasDisponibles;

    private Integer stock;

    @Column(name = "ruta_imagen")
    private String rutaImagen;

    private boolean activo = true;
}
