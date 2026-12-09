package com.gamelog.dto;

import com.gamelog.model.Estado;
import com.gamelog.model.Juego;

import java.time.LocalDate;

/**
 * Juego de la biblioteca. Mantiene titulo, plataforma y genero (del catálogo) para que el
 * agente y el frontend sigan leyendo lo mismo. portadaUrl = propia o, si no hay, la del catálogo.
 */
public record JuegoResponse(
        Long id,
        Long catalogoId,
        String titulo,
        String plataforma,
        String genero,
        int anio,
        Estado estado,
        int horasJugadas,
        Integer puntuacion,
        String resena,
        String portadaUrl,
        String portadaPropia,
        LocalDate fechaInicio,
        LocalDate fechaFin
) {

    public static JuegoResponse de(Juego j) {
        return new JuegoResponse(j.getId(), j.getCatalogo().getId(), j.getTitulo(), j.getPlataforma(),
                j.getGenero(), j.getCatalogo().getAnio(), j.getEstado(), j.getHorasJugadas(), j.getPuntuacion(),
                j.getResena(), j.getPortadaVisible(), j.getPortadaUrl(), j.getFechaInicio(), j.getFechaFin());
    }
}
