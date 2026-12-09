package com.gamelog.dto;

import com.gamelog.model.Estado;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** HU-03 (spec 002): agregar un juego del catálogo a la biblioteca. */
public record AgregarJuegoRequest(
        @NotNull(message = "Elige un juego del catálogo")
        Long catalogoId,

        Estado estado,

        @Min(value = 0, message = "Las horas jugadas no pueden ser negativas")
        Integer horasJugadas
) {
}
