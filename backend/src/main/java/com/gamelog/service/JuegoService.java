package com.gamelog.service;

import com.gamelog.dto.AgregarJuegoRequest;
import com.gamelog.dto.JuegoUpdateRequest;
import com.gamelog.exception.ConflictoException;
import com.gamelog.exception.NoEncontradoException;
import com.gamelog.model.Estado;
import com.gamelog.model.Juego;
import com.gamelog.model.JuegoCatalogo;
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
    private final CatalogoService catalogo;
    private final ApplicationEventPublisher eventos;
    private final Clock reloj;

    public JuegoService(JuegoRepository juegos, JugadorService jugadores, CatalogoService catalogo,
                        ApplicationEventPublisher eventos, Clock reloj) {
        this.juegos = juegos;
        this.jugadores = jugadores;
        this.catalogo = catalogo;
        this.eventos = eventos;
        this.reloj = reloj;
    }

    /** HU-04: biblioteca del jugador con filtros opcionales. */
    @Transactional(readOnly = true)
    public List<Juego> listar(Long jugadorId, Estado estado, String genero) {
        jugadores.buscarPorId(jugadorId);
        return juegos.findByJugadorIdOrderByCatalogoTituloAsc(jugadorId).stream()
                .filter(j -> estado == null || j.getEstado() == estado)
                .filter(j -> genero == null || genero.isBlank() || j.getGenero().equalsIgnoreCase(genero.trim()))
                .toList();
    }

    /** HU-08: búsqueda por parte del título (la usa el agente). */
    @Transactional(readOnly = true)
    public List<Juego> buscar(Long jugadorId, String titulo) {
        jugadores.buscarPorId(jugadorId);
        return juegos.findByJugadorIdAndCatalogoTituloContainingIgnoreCaseOrderByCatalogoTituloAsc(
                jugadorId, titulo == null ? "" : titulo.trim());
    }

    @Transactional(readOnly = true)
    public Juego obtener(Long id) {
        return juegos.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el juego " + id));
    }

    /** HU-03 (spec 002): agregar un juego del catálogo a la biblioteca. */
    @Transactional
    public Juego crear(Long jugadorId, AgregarJuegoRequest req) {
        Jugador jugador = jugadores.buscarPorId(jugadorId);
        JuegoCatalogo deCatalogo = catalogo.obtener(req.catalogoId());
        if (juegos.existsByJugadorIdAndCatalogoId(jugadorId, deCatalogo.getId())) {
            throw new ConflictoException("Ya tienes " + deCatalogo.getTitulo() + " en tu biblioteca");
        }
        Juego juego = new Juego(jugador, deCatalogo);
        juego.setHorasJugadas(req.horasJugadas() == null ? 0 : req.horasJugadas());
        cambiarEstado(juego, req.estado() == null ? Estado.PENDIENTE : req.estado(), null);
        return juegos.save(juego);
    }

    /**
     * HU-05 y HU-06 (spec 002): el jugador solo cambia sus datos. Estado y horas en null se
     * conservan; puntuación, reseña y portada se reemplazan (null o vacío = se borran).
     * Si pasa a TERMINADO se pide el correo de felicitación.
     */
    @Transactional
    public Juego actualizar(Long id, JuegoUpdateRequest req) {
        Juego juego = obtener(id);
        Estado anterior = juego.getEstado();

        if (req.horasJugadas() != null) juego.setHorasJugadas(req.horasJugadas());
        juego.setPuntuacion(req.puntuacion());
        juego.setResena(vacioANull(req.resena()));
        juego.setPortadaUrl(vacioANull(req.portadaUrl()));
        cambiarEstado(juego, req.estado() == null ? anterior : req.estado(), anterior);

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

    /** HU-05 CA5: quitar de la biblioteca. El juego sigue en el catálogo. */
    @Transactional
    public void borrar(Long id) {
        juegos.delete(obtener(id));
    }

    /** Cambia el estado y ajusta las fechas (spec 001, HU-05 CA2). */
    private void cambiarEstado(Juego juego, Estado nuevo, Estado anterior) {
        juego.setEstado(nuevo);
        LocalDate hoy = LocalDate.now(reloj);
        switch (nuevo) {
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
                if (juego.getFechaFin() == null || anterior != nuevo) juego.setFechaFin(hoy);
            }
        }
    }

    private static String vacioANull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
