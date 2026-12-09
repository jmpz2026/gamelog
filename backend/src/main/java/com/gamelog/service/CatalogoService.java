package com.gamelog.service;

import com.gamelog.exception.NoEncontradoException;
import com.gamelog.model.JuegoCatalogo;
import com.gamelog.repository.CatalogoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** HU-09 (spec 002): catálogo común de juegos. */
@Service
public class CatalogoService {

    private final CatalogoRepository catalogo;

    public CatalogoService(CatalogoRepository catalogo) {
        this.catalogo = catalogo;
    }

    @Transactional(readOnly = true)
    public List<JuegoCatalogo> listar(String q, String genero) {
        String texto = q == null ? "" : q.trim().toLowerCase();
        return catalogo.findAllByOrderByTituloAsc().stream()
                .filter(c -> texto.isEmpty() || c.getTitulo().toLowerCase().contains(texto))
                .filter(c -> genero == null || genero.isBlank() || c.getGenero().equalsIgnoreCase(genero.trim()))
                .toList();
    }

    @Transactional(readOnly = true)
    public JuegoCatalogo obtener(Long id) {
        return catalogo.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el juego " + id + " en el catálogo"));
    }
}
