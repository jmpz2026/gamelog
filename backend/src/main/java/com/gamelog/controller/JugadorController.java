package com.gamelog.controller;

import com.gamelog.dto.Estadisticas;
import com.gamelog.dto.AgregarJuegoRequest;
import com.gamelog.dto.JuegoResponse;
import com.gamelog.dto.JugadorRequest;
import com.gamelog.dto.JugadorResponse;
import com.gamelog.model.Estado;
import com.gamelog.service.EstadisticasService;
import com.gamelog.service.JuegoService;
import com.gamelog.service.JugadorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/jugadores")
public class JugadorController {

    private final JugadorService jugadores;
    private final JuegoService juegos;
    private final EstadisticasService estadisticas;

    public JugadorController(JugadorService jugadores, JuegoService juegos, EstadisticasService estadisticas) {
        this.jugadores = jugadores;
        this.juegos = juegos;
        this.estadisticas = estadisticas;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JugadorResponse registrar(@Valid @RequestBody JugadorRequest req) {
        return JugadorResponse.de(jugadores.registrar(req));
    }

    @GetMapping
    public JugadorResponse buscarPorEmail(@RequestParam String email) {
        return JugadorResponse.de(jugadores.buscarPorEmail(email));
    }

    @GetMapping("/{id}/juegos")
    public List<JuegoResponse> listarJuegos(@PathVariable Long id,
                                            @RequestParam(required = false) Estado estado,
                                            @RequestParam(required = false) String genero) {
        return juegos.listar(id, estado, genero).stream().map(JuegoResponse::de).toList();
    }

    @GetMapping("/{id}/juegos/buscar")
    public List<JuegoResponse> buscarJuegos(@PathVariable Long id, @RequestParam String titulo) {
        return juegos.buscar(id, titulo).stream().map(JuegoResponse::de).toList();
    }

    @PostMapping("/{id}/juegos")
    @ResponseStatus(HttpStatus.CREATED)
    public JuegoResponse crearJuego(@PathVariable Long id, @Valid @RequestBody AgregarJuegoRequest req) {
        return JuegoResponse.de(juegos.crear(id, req));
    }

    @GetMapping("/{id}/estadisticas")
    public Estadisticas estadisticas(@PathVariable Long id) {
        return estadisticas.calcular(id);
    }
}
