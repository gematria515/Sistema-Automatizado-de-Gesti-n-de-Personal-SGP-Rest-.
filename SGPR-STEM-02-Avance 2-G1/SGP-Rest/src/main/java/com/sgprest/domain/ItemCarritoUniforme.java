package com.sgprest.domain;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemCarritoUniforme implements Serializable {
    private static final long serialVersionUID = 1L;

    private Uniforme uniforme;
    private String talla;
    private int cantidad;
}