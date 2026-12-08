package com.gamelog.service;

import com.gamelog.dto.JugadorRequest;
import com.gamelog.exception.ConflictoException;
import com.gamelog.exception.NoEncontradoException;
import com.gamelog.model.Jugador;
import com.gamelog.notify.NotificacionEvento;
import com.gamelog.repository.JugadorRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Map;

@Service
public class JugadorService {

    private final JugadorRepository jugadores;
    private final ApplicationEventPublisher eventos;

    public JugadorService(JugadorRepository jugadores, ApplicationEventPublisher eventos) {
        this.jugadores = jugadores;
        this.eventos = eventos;
    }

    /** HU-01: registra al jugador y pide el correo de bienvenida. */
    @Transactional
    public Jugador registrar(JugadorRequest req) {
        String email = normalizar(req.email());
        if (jugadores.existsByEmail(email)) {
            throw new ConflictoException("Ya existe un jugador con el email " + email);
        }
        Jugador jugador = jugadores.save(new Jugador(req.nombre().trim(), email));
        eventos.publishEvent(new NotificacionEvento(
                NotificacionEvento.Tipo.BIENVENIDA, jugador.getEmail(), jugador.getNombre(), Map.of()));
        return jugador;
    }

    /** HU-02: "entrar" con el email. */
    @Transactional(readOnly = true)
    public Jugador buscarPorEmail(String email) {
        String limpio = normalizar(email);
        return jugadores.findByEmail(limpio)
                .orElseThrow(() -> new NoEncontradoException("No hay ningún jugador con el email " + limpio));
    }

    @Transactional(readOnly = true)
    public Jugador buscarPorId(Long id) {
        return jugadores.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el jugador " + id));
    }

    static String normalizar(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
