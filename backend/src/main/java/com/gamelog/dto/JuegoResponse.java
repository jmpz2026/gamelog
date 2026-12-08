package com.gamelog.dto;

import com.gamelog.model.Estado;
import com.gamelog.model.Juego;

import java.time.LocalDate;

public record JuegoResponse(
        Long id,
        String titulo,
        String plataforma,
        String genero,
        Estado estado,
        int horasJugadas,
        Integer puntuacion,
        String resena,
        String portadaUrl,
        LocalDate fechaInicio,
        LocalDate fechaFin
) {

    public static JuegoResponse de(Juego j) {
        return new JuegoResponse(j.getId(), j.getTitulo(), j.getPlataforma(), j.getGenero(), j.getEstado(),
                j.getHorasJugadas(), j.getPuntuacion(), j.getResena(), j.getPortadaUrl(),
                j.getFechaInicio(), j.getFechaFin());
    }
}
