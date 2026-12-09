package com.gamelog.dto;

import com.gamelog.model.Estado;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * HU-05 (spec 002): solo los datos del jugador. Título, plataforma y género vienen del
 * catálogo; si llegan en el JSON se ignoran.
 */
public record JuegoUpdateRequest(
        Estado estado,

        @Min(value = 0, message = "Las horas jugadas no pueden ser negativas")
        Integer horasJugadas,

        @Min(value = 1, message = "La puntuación mínima es 1")
        @Max(value = 10, message = "La puntuación máxima es 10")
        Integer puntuacion,

        @Size(max = 1000, message = "La reseña no puede superar 1000 caracteres")
        String resena,

        @Size(max = 500, message = "La URL de la portada no puede superar 500 caracteres")
        String portadaUrl
) {
}
