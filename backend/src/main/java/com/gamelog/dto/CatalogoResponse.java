package com.gamelog.dto;

import com.gamelog.model.JuegoCatalogo;

public record CatalogoResponse(Long id, String titulo, String plataforma, String genero, int anio, String portadaUrl) {

    public static CatalogoResponse de(JuegoCatalogo c) {
        return new CatalogoResponse(c.getId(), c.getTitulo(), c.getPlataforma(), c.getGenero(), c.getAnio(),
                c.getPortadaUrl());
    }
}
