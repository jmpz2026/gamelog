package com.gamelog.repository;

import com.gamelog.model.Juego;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JuegoRepository extends JpaRepository<Juego, Long> {

    List<Juego> findByJugadorIdOrderByCatalogoTituloAsc(Long jugadorId);

    List<Juego> findByJugadorIdAndCatalogoTituloContainingIgnoreCaseOrderByCatalogoTituloAsc(
            Long jugadorId, String titulo);

    boolean existsByJugadorIdAndCatalogoId(Long jugadorId, Long catalogoId);
}
