package com.gamelog.service;

import com.gamelog.dto.Estadisticas;
import com.gamelog.dto.Estadisticas.HorasGenero;
import com.gamelog.dto.Estadisticas.Logro;
import com.gamelog.dto.JuegoResponse;
import com.gamelog.model.Estado;
import com.gamelog.model.Juego;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/** HU-07: resumen de la biblioteca de un jugador. */
@Service
public class EstadisticasService {

    private final JuegoService juegos;

    public EstadisticasService(JuegoService juegos) {
        this.juegos = juegos;
    }

    @Transactional(readOnly = true)
    public Estadisticas calcular(Long jugadorId) {
        List<Juego> lista = juegos.listar(jugadorId, null, null);

        Map<Estado, Long> porEstado = new EnumMap<>(Estado.class);
        for (Estado e : Estado.values()) porEstado.put(e, 0L);
        lista.forEach(j -> porEstado.merge(j.getEstado(), 1L, Long::sum));

        int horasTotales = lista.stream().mapToInt(Juego::getHorasJugadas).sum();

        Map<String, Integer> horasMap = lista.stream().collect(Collectors.groupingBy(
                Juego::getGenero, LinkedHashMap::new, Collectors.summingInt(Juego::getHorasJugadas)));
        List<HorasGenero> horasPorGenero = horasMap.entrySet().stream()
                .map(e -> new HorasGenero(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingInt(HorasGenero::horas).reversed())
                .toList();

        List<JuegoResponse> top = lista.stream()
                .filter(j -> j.getPuntuacion() != null)
                .sorted(Comparator.comparing(Juego::getPuntuacion).reversed()
                        .thenComparing(Juego::getHorasJugadas, Comparator.reverseOrder()))
                .limit(3)
                .map(JuegoResponse::de)
                .toList();

        long terminados = porEstado.get(Estado.TERMINADO);
        long resenas = lista.stream().map(Juego::getResena).filter(Objects::nonNull).count();
        List<Logro> logros = List.of(
                new Logro("Primera victoria", "Termina tu primer juego", terminados >= 1),
                new Logro("Completista", "Termina 5 juegos", terminados >= 5),
                new Logro("Coleccionista", "Ten 10 juegos en tu biblioteca", lista.size() >= 10),
                new Logro("Maratonista", "Acumula 100 horas de juego", horasTotales >= 100),
                new Logro("Crítico", "Escribe 5 reseñas", resenas >= 5));

        return new Estadisticas(lista.size(), porEstado, horasTotales, horasPorGenero, top, logros);
    }
}
