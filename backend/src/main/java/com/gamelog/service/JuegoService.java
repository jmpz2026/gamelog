package com.gamelog.service;

import com.gamelog.dto.JuegoRequest;
import com.gamelog.exception.ConflictoException;
import com.gamelog.exception.NoEncontradoException;
import com.gamelog.model.Estado;
import com.gamelog.model.Juego;
import com.gamelog.model.Jugador;
import com.gamelog.notify.NotificacionEvento;
import com.gamelog.repository.JuegoRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class JuegoService {

    private final JuegoRepository juegos;
    private final JugadorService jugadores;
    private final ApplicationEventPublisher eventos;
    private final Clock reloj;

    public JuegoService(JuegoRepository juegos, JugadorService jugadores,
                        ApplicationEventPublisher eventos, Clock reloj) {
        this.juegos = juegos;
        this.jugadores = jugadores;
        this.eventos = eventos;
        this.reloj = reloj;
    }

    /** HU-04: biblioteca del jugador con filtros opcionales. */
    @Transactional(readOnly = true)
    public List<Juego> listar(Long jugadorId, Estado estado, String genero) {
        jugadores.buscarPorId(jugadorId);
        return juegos.findByJugadorIdOrderByTituloAsc(jugadorId).stream()
                .filter(j -> estado == null || j.getEstado() == estado)
                .filter(j -> genero == null || genero.isBlank() || j.getGenero().equalsIgnoreCase(genero.trim()))
                .toList();
    }

    /** HU-08: búsqueda por parte del título (la usa el agente). */
    @Transactional(readOnly = true)
    public List<Juego> buscar(Long jugadorId, String titulo) {
        jugadores.buscarPorId(jugadorId);
        return juegos.findByJugadorIdAndTituloContainingIgnoreCaseOrderByTituloAsc(
                jugadorId, titulo == null ? "" : titulo.trim());
    }

    @Transactional(readOnly = true)
    public Juego obtener(Long id) {
        return juegos.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el juego " + id));
    }

    /** HU-03: agregar un juego. */
    @Transactional
    public Juego crear(Long jugadorId, JuegoRequest req) {
        Jugador jugador = jugadores.buscarPorId(jugadorId);
        if (juegos.existsByJugadorIdAndTituloIgnoreCaseAndPlataformaIgnoreCase(
                jugadorId, req.titulo().trim(), req.plataforma().trim())) {
            throw duplicado(req);
        }
        Juego juego = new Juego(jugador);
        aplicar(juego, req);
        return juegos.save(juego);
    }

    /** HU-05 y HU-06: editar; si pasa a TERMINADO se pide el correo de felicitación. */
    @Transactional
    public Juego actualizar(Long id, JuegoRequest req) {
        Juego juego = obtener(id);
        Long jugadorId = juego.getJugador().getId();
        if (juegos.existsByJugadorIdAndTituloIgnoreCaseAndPlataformaIgnoreCaseAndIdNot(
                jugadorId, req.titulo().trim(), req.plataforma().trim(), id)) {
            throw duplicado(req);
        }
        Estado anterior = juego.getEstado();
        aplicar(juego, req);

        if (anterior != Estado.TERMINADO && juego.getEstado() == Estado.TERMINADO) {
            Jugador jugador = juego.getJugador();
            Map<String, Object> datos = new HashMap<>();
            datos.put("titulo", juego.getTitulo());
            datos.put("horas", juego.getHorasJugadas());
            datos.put("puntuacion", juego.getPuntuacion());
            eventos.publishEvent(new NotificacionEvento(
                    NotificacionEvento.Tipo.JUEGO_TERMINADO, jugador.getEmail(), jugador.getNombre(), datos));
        }
        return juego;
    }

    /** HU-05: borrar. */
    @Transactional
    public void borrar(Long id) {
        juegos.delete(obtener(id));
    }

    /** Copia los datos del pedido y ajusta las fechas según el estado (HU-05 CA2). */
    private void aplicar(Juego juego, JuegoRequest req) {
        Estado anterior = juego.getId() == null ? null : juego.getEstado();
        juego.setTitulo(req.titulo().trim());
        juego.setPlataforma(req.plataforma().trim());
        juego.setGenero(req.genero().trim());
        juego.setEstado(req.estado() == null ? Estado.PENDIENTE : req.estado());
        juego.setHorasJugadas(req.horasJugadas() == null ? 0 : req.horasJugadas());
        juego.setPuntuacion(req.puntuacion());
        juego.setResena(vacioANull(req.resena()));
        juego.setPortadaUrl(vacioANull(req.portadaUrl()));

        LocalDate hoy = LocalDate.now(reloj);
        switch (juego.getEstado()) {
            case PENDIENTE -> {
                juego.setFechaInicio(null);
                juego.setFechaFin(null);
            }
            case JUGANDO -> {
                if (juego.getFechaInicio() == null) juego.setFechaInicio(hoy);
                juego.setFechaFin(null);
            }
            case TERMINADO, ABANDONADO -> {
                if (juego.getFechaInicio() == null) juego.setFechaInicio(hoy);
                // La fecha de fin es la del último cambio a TERMINADO o ABANDONADO.
                if (juego.getFechaFin() == null || anterior != juego.getEstado()) juego.setFechaFin(hoy);
            }
        }
    }

    private static ConflictoException duplicado(JuegoRequest req) {
        return new ConflictoException("Ya tienes " + req.titulo().trim() + " en " + req.plataforma().trim());
    }

    private static String vacioANull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
