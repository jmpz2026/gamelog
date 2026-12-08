package com.gamelog.dto;

import com.gamelog.model.Estado;

import java.util.List;
import java.util.Map;

public record Estadisticas(
        int totalJuegos,
        Map<Estado, Long> porEstado,
        int horasTotales,
        List<HorasGenero> horasPorGenero,
        List<JuegoResponse> topPuntuados,
        List<Logro> logros
) {

    public record HorasGenero(String genero, int horas) {
    }

    public record Logro(String nombre, String descripcion, boolean desbloqueado) {
    }
}
