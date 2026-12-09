package com.gamelog.service;

import com.gamelog.dto.AgregarJuegoRequest;
import com.gamelog.dto.Estadisticas;
import com.gamelog.dto.JuegoUpdateRequest;
import com.gamelog.dto.JugadorRequest;
import com.gamelog.exception.ConflictoException;
import com.gamelog.exception.NoEncontradoException;
import com.gamelog.model.Estado;
import com.gamelog.model.Juego;
import com.gamelog.model.Jugador;
import com.gamelog.notify.NotificacionEvento;
import com.gamelog.repository.CatalogoRepository;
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
    @Autowired CatalogoRepository catalogoRepository;
    @Autowired ApplicationEvents eventos;

    private Jugador ana;

    @BeforeEach
    void preparar() {
        juegoRepository.deleteAll();
        jugadorRepository.deleteAll();
        ana = jugadorService.registrar(new JugadorRequest("Ana", "  ANA@Mail.com "));
    }

    private long catalogo(String titulo) {
        return catalogoRepository.findAllByOrderByTituloAsc().stream()
                .filter(c -> c.getTitulo().equals(titulo)).findFirst().orElseThrow().getId();
    }

    /** Agrega un juego del catálogo y, si se indica estado, le pone estado, horas y nota. */
    private Juego agregar(String titulo, Estado estado, int horas, Integer nota) {
        Juego j = juegoService.crear(ana.getId(), new AgregarJuegoRequest(catalogo(titulo), null, null));
        return estado == null ? j : juegoService.actualizar(j.getId(), cambios(estado, horas, nota));
    }

    private static JuegoUpdateRequest cambios(Estado estado, int horas, Integer nota) {
        return new JuegoUpdateRequest(estado, horas, nota, null, null);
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
    void catalogoPredefinidoSeCargaAlArrancar() {
        assertThat(catalogoRepository.count()).isEqualTo(32);
    }

    @Test
    void juegoDuplicadoDaConflictoYCatalogoInexistenteNoExiste() {
        agregar("Hades", null, 0, null);
        assertThatThrownBy(() -> agregar("Hades", null, 0, null)).isInstanceOf(ConflictoException.class);
        assertThatThrownBy(() -> juegoService.crear(ana.getId(), new AgregarJuegoRequest(999_999L, null, null)))
                .isInstanceOf(NoEncontradoException.class);
    }

    @Test
    void datosDelJuegoVienenDelCatalogoYLaPortadaPropiaManda() {
        Juego j = agregar("Celeste", null, 0, null);
        assertThat(j.getGenero()).isEqualTo("Plataformas");
        assertThat(j.getPortadaVisible()).contains("504230");

        j = juegoService.actualizar(j.getId(), new JuegoUpdateRequest(null, 3, 8, "Buenísimo", "https://img/mia.png"));
        assertThat(j.getPortadaVisible()).isEqualTo("https://img/mia.png");
        assertThat(j.getEstado()).isEqualTo(Estado.PENDIENTE);
        assertThat(j.getTitulo()).isEqualTo("Celeste");

        j = juegoService.actualizar(j.getId(), new JuegoUpdateRequest(null, 3, 8, "Buenísimo", " "));
        assertThat(j.getPortadaVisible()).contains("504230");
    }

    @Test
    void fechasSiguenAlEstado() {
        Juego j = agregar("Celeste", null, 0, null);
        assertThat(j.getEstado()).isEqualTo(Estado.PENDIENTE);
        assertThat(j.getFechaInicio()).isNull();

        j = juegoService.actualizar(j.getId(), cambios(Estado.JUGANDO, 5, null));
        assertThat(j.getFechaInicio()).isEqualTo(LocalDate.now());
        assertThat(j.getFechaFin()).isNull();

        j = juegoService.actualizar(j.getId(), cambios(Estado.TERMINADO, 12, 9));
        assertThat(j.getFechaFin()).isEqualTo(LocalDate.now());
    }

    @Test
    void correoDeTerminadoSoloAlCambiarDeEstado() {
        Juego j = agregar("Hollow Knight", Estado.JUGANDO, 10, null);
        juegoService.actualizar(j.getId(), cambios(Estado.TERMINADO, 40, 10));
        juegoService.actualizar(j.getId(), cambios(Estado.TERMINADO, 41, 10));

        assertThat(eventosDeTipo(NotificacionEvento.Tipo.JUEGO_TERMINADO)).isEqualTo(1);
    }

    @Test
    void estadisticasYLogros() {
        agregar("Hades", Estado.TERMINADO, 60, 9);
        agregar("Dead Cells", Estado.JUGANDO, 20, 7);
        agregar("Persona 5 Royal", Estado.TERMINADO, 100, 10);
        agregar("Elden Ring", null, 0, null);

        Estadisticas e = estadisticasService.calcular(ana.getId());

        assertThat(e.totalJuegos()).isEqualTo(4);
        assertThat(e.horasTotales()).isEqualTo(180);
        assertThat(e.porEstado().get(Estado.TERMINADO)).isEqualTo(2);
        assertThat(e.horasPorGenero().get(0).genero()).isEqualTo("RPG");
        assertThat(e.topPuntuados()).extracting("titulo").containsExactly("Persona 5 Royal", "Hades", "Dead Cells");
        assertThat(e.logros()).filteredOn("nombre", "Maratonista").extracting("desbloqueado").containsExactly(true);
        assertThat(e.logros()).filteredOn("nombre", "Completista").extracting("desbloqueado").containsExactly(false);
    }

    @Test
    void filtrosYBusqueda() {
        agregar("Hollow Knight", Estado.TERMINADO, 60, 9);
        agregar("Hollow Knight: Silksong", Estado.JUGANDO, 10, null);
        agregar("Persona 5 Royal", null, 0, null);

        assertThat(juegoService.listar(ana.getId(), Estado.JUGANDO, null)).hasSize(1);
        assertThat(juegoService.listar(ana.getId(), null, "rpg")).hasSize(1);
        assertThat(juegoService.buscar(ana.getId(), "hollow")).hasSize(2);
    }
}
