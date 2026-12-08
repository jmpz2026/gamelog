package com.gamelog.dto;

import com.gamelog.model.Estado;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JuegoRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 120, message = "El título no puede superar 120 caracteres")
        String titulo,

        @NotBlank(message = "La plataforma es obligatoria")
        @Size(max = 40, message = "La plataforma no puede superar 40 caracteres")
        String plataforma,

        @NotBlank(message = "El género es obligatorio")
        @Size(max = 40, message = "El género no puede superar 40 caracteres")
        String genero,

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
