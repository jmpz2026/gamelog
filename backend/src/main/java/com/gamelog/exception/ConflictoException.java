package com.gamelog.exception;

/** Dato duplicado: se responde 409. */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
