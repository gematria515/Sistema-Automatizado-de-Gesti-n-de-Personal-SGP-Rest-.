package com.sgprest.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import lombok.Data;

@Data
@Entity
@Table(name = "requisicion_detalle")
public class RequisicionDetalle implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle")
    private Long idDetalle;

    @ManyToOne
    @JoinColumn(name = "id_requisicion", nullable = false)
    private RequisicionUniforme requisicion;

    @ManyToOne
    @JoinColumn(name = "id_uniforme", nullable = false)
    private Uniforme uniforme;

    private String talla;
    private Integer cantidad;
}
