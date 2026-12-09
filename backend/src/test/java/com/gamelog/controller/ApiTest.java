package com.gamelog.controller;

import com.gamelog.repository.JuegoRepository;
import com.gamelog.repository.JugadorRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Recorre el contrato REST de plan.md: códigos HTTP, JSON de error y CORS. */
@SpringBootTest
@AutoConfigureMockMvc
class ApiTest {

    @Autowired MockMvc mvc;
    @Autowired JuegoRepository juegos;
    @Autowired JugadorRepository jugadores;

    @BeforeEach
    void limpiar() {
        juegos.deleteAll();
        jugadores.deleteAll();
    }

    private long registrar() throws Exception {
        String json = mvc.perform(post("/api/jugadores").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"email\":\"ana@mail.com\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }

    @Test
    void recorridoCompleto() throws Exception {
        long id = registrar();

        String catalogo = mvc.perform(get("/api/catalogo").param("q", "hades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andReturn().getResponse().getContentAsString();
        long hades = ((Number) JsonPath.read(catalogo, "$[0].id")).longValue();
        mvc.perform(get("/api/catalogo").param("genero", "rpg")).andExpect(jsonPath("$.length()").value(7));
        mvc.perform(get("/api/catalogo/999999")).andExpect(status().isNotFound());

        mvc.perform(get("/api/jugadores").param("email", "ANA@mail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana"));

        String juego = mvc.perform(post("/api/jugadores/" + id + "/juegos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"catalogoId\":" + hades + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.genero").value("Roguelike"))
                .andExpect(jsonPath("$.portadaUrl").value(containsString("1145360")))
                .andReturn().getResponse().getContentAsString();
        long juegoId = ((Number) JsonPath.read(juego, "$.id")).longValue();

        mvc.perform(post("/api/jugadores/" + id + "/juegos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"catalogoId\":" + hades + "}"))
                .andExpect(status().isConflict());

        // Título, plataforma y género vienen del catálogo: si llegan en el PUT se ignoran.
        mvc.perform(put("/api/juegos/" + juegoId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Otro\",\"plataforma\":\"PS1\",\"genero\":\"Terror\","
                                + "\"estado\":\"TERMINADO\",\"horasJugadas\":60,\"puntuacion\":9}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaFin").isNotEmpty())
                .andExpect(jsonPath("$.titulo").value("Hades"))
                .andExpect(jsonPath("$.genero").value("Roguelike"));

        mvc.perform(get("/api/jugadores/" + id + "/juegos").param("estado", "TERMINADO"))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/jugadores/" + id + "/juegos/buscar").param("titulo", "had"))
                .andExpect(jsonPath("$[0].titulo").value("Hades"));
        mvc.perform(get("/api/jugadores/" + id + "/estadisticas"))
                .andExpect(jsonPath("$.horasTotales").value(60))
                .andExpect(jsonPath("$.porEstado.TERMINADO").value(1));

        mvc.perform(delete("/api/juegos/" + juegoId)).andExpect(status().isNoContent());
        mvc.perform(get("/api/juegos/" + juegoId)).andExpect(status().isNotFound());
    }

    @Test
    void erroresDevuelvenJson() throws Exception {
        registrar();
        mvc.perform(post("/api/jugadores").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"email\":\"ana@mail.com\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());
        mvc.perform(post("/api/jugadores").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"A\",\"email\":\"no-es-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
        mvc.perform(get("/api/jugadores").param("email", "nadie@mail.com"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/jugadores/1/juegos").param("estado", "VOLANDO"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void corsPermiteElFrontend() throws Exception {
        mvc.perform(get("/api/jugadores").param("email", "x@mail.com").header("Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }
}
