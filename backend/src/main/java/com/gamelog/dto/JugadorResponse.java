package com.gamelog.dto;

import com.gamelog.model.Jugador;

import java.time.LocalDateTime;

public record JugadorResponse(Long id, String nombre, String email, LocalDateTime creadoEn) {

    public static JugadorResponse de(Jugador j) {
        return new JugadorResponse(j.getId(), j.getNombre(), j.getEmail(), j.getCreadoEn());
    }
}
