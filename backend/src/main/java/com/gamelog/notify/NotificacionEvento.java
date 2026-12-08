package com.gamelog.notify;

import java.util.Map;

/**
 * Pedido de correo. Lo publica un servicio dentro de su transacción;
 * {@link NotificacionClient} lo envía solo si la transacción se confirma.
 */
public record NotificacionEvento(Tipo tipo, String para, String nombre, Map<String, Object> datos) {

    public enum Tipo {
        BIENVENIDA,
        JUEGO_TERMINADO
    }
}
