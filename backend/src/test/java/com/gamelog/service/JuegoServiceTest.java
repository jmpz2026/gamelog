package com.gamelog.service;

import com.gamelog.dto.Estadisticas;
import com.gamelog.dto.JuegoRequest;
import com.gamelog.dto.JugadorRequest;
import com.gamelog.exception.ConflictoException;
import com.gamelog.model.Estado;
import com.gamelog.model.Juego;
import com.gamelog.model.Jugador;
import com.gamelog.notify.NotificacionEvento;
import com.gamelog.repository.JuegoRepository;
import com.gamelog.repository.JugadorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@RecordApplicationEvents
class JuegoServiceTest {

    @Autowired JugadorService jugadorService;
    @Autowired JuegoService juegoService;
    @Autowired EstadisticasService estadisticasService;
    @Autowired JuegoRepository juegoRepository;
    @Autowired JugadorRepository jugadorRepository;
    @Autowired ApplicationEvents eventos;

    private Jugador ana;

    @BeforeEach
    void preparar() {
        juegoRepository.deleteAll();
        jugadorRepository.deleteAll();
        ana = jugadorService.registrar(new JugadorRequest("Ana", "  ANA@Mail.com "));
    }

    private static JuegoRequest juego(String titulo, String genero, Estado estado, int horas, Integer nota) {
        return new JuegoRequest(titulo, "PC", genero, estado, horas, nota, null, null);
    }

    private long eventosDeTipo(NotificacionEvento.Tipo tipo) {
        return eventos.stream(NotificacionEvento.class).filter(e -> e.tipo() == tipo).count();
    }

    @Test
    void registroNormalizaEmailYPideBienvenida() {
        assertThat(ana.getEmail()).isEqualTo("ana@mail.com");
        assertThat(eventosDeTipo(NotificacionEvento.Tipo.BIENVENIDA)).isEqualTo(1);
    }

    @Test
    void emailDuplicadoDaConflicto() {
        assertThatThrownBy(() -> jugadorService.registrar(new JugadorRequest("Otra", "ana@mail.com")))
                .isInstanceOf(ConflictoException.class);
    }

    @Test
    void juegoDuplicadoEnLaMismaPlataformaDaConflicto() {
        juegoService.crear(ana.getId(), juego("Hades", "Roguelike", null, 0, null));
        assertThatThrownBy(() -> juegoService.crear(ana.getId(), juego("hades", "Roguelike", null, 0, null)))
                .isInstanceOf(ConflictoException.class);
    }

    @Test
    void fechasSiguenAlEstado() {
        Juego j = juegoService.crear(ana.getId(), juego("Celeste", "Plataformas", null, 0, null));
        assertThat(j.getEstado()).isEqualTo(Estado.PENDIENTE);
        assertThat(j.getFechaInicio()).isNull();

        j = juegoService.actualizar(j.getId(), juego("Celeste", "Plataformas", Estado.JUGANDO, 5, null));
        assertThat(j.getFechaInicio()).isEqualTo(LocalDate.now());
        assertThat(j.getFechaFin()).isNull();

        j = juegoService.actualizar(j.getId(), juego("Celeste", "Plataformas", Estado.TERMINADO, 12, 9));
        assertThat(j.getFechaFin()).isEqualTo(LocalDate.now());
    }

    @Test
    void correoDeTerminadoSoloAlCambiarDeEstado() {
        Juego j = juegoService.crear(ana.getId(), juego("Hollow Knight", "Metroidvania", Estado.JUGANDO, 10, null));
        juegoService.actualizar(j.getId(), juego("Hollow Knight", "Metroidvania", Estado.TERMINADO, 40, 10));
        juegoService.actualizar(j.getId(), juego("Hollow Knight", "Metroidvania", Estado.TERMINADO, 41, 10));

        assertThat(eventosDeTipo(NotificacionEvento.Tipo.JUEGO_TERMINADO)).isEqualTo(1);
    }

    @Test
    void estadisticasYLogros() {
        juegoService.crear(ana.getId(), juego("Hades", "Roguelike", Estado.TERMINADO, 60, 9));
        juegoService.crear(ana.getId(), juego("Dead Cells", "Roguelike", Estado.JUGANDO, 20, 7));
        juegoService.crear(ana.getId(), juego("Persona 5", "RPG", Estado.TERMINADO, 100, 10));
        juegoService.crear(ana.getId(), juego("Elden Ring", "RPG", Estado.PENDIENTE, 0, null));

        Estadisticas e = estadisticasService.calcular(ana.getId());

        assertThat(e.totalJuegos()).isEqualTo(4);
        assertThat(e.horasTotales()).isEqualTo(180);
        assertThat(e.porEstado().get(Estado.TERMINADO)).isEqualTo(2);
        assertThat(e.horasPorGenero().get(0).genero()).isEqualTo("RPG");
        assertThat(e.topPuntuados()).extracting("titulo").containsExactly("Persona 5", "Hades", "Dead Cells");
        assertThat(e.logros()).filteredOn("nombre", "Maratonista").extracting("desbloqueado").containsExactly(true);
        assertThat(e.logros()).filteredOn("nombre", "Completista").extracting("desbloqueado").containsExactly(false);
    }

    @Test
    void filtrosYBusqueda() {
        juegoService.crear(ana.getId(), juego("Hades", "Roguelike", Estado.TERMINADO, 60, 9));
        juegoService.crear(ana.getId(), juego("Hades II", "Roguelike", Estado.JUGANDO, 10, null));
        juegoService.crear(ana.getId(), juego("Persona 5", "RPG", Estado.PENDIENTE, 0, null));

        assertThat(juegoService.listar(ana.getId(), Estado.JUGANDO, null)).hasSize(1);
        assertThat(juegoService.listar(ana.getId(), null, "rpg")).hasSize(1);
        assertThat(juegoService.buscar(ana.getId(), "hades")).hasSize(2);
    }
}
