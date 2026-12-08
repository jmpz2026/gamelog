package com.gamelog.repository;

import com.gamelog.model.Juego;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JuegoRepository extends JpaRepository<Juego, Long> {

    List<Juego> findByJugadorIdOrderByTituloAsc(Long jugadorId);

    List<Juego> findByJugadorIdAndTituloContainingIgnoreCaseOrderByTituloAsc(Long jugadorId, String titulo);

    boolean existsByJugadorIdAndTituloIgnoreCaseAndPlataformaIgnoreCase(Long jugadorId, String titulo, String plataforma);

    boolean existsByJugadorIdAndTituloIgnoreCaseAndPlataformaIgnoreCaseAndIdNot(
            Long jugadorId, String titulo, String plataforma, Long id);
}
