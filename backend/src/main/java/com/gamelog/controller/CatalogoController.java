package com.gamelog.controller;

import com.gamelog.dto.CatalogoResponse;
import com.gamelog.service.CatalogoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalogo")
public class CatalogoController {

    private final CatalogoService catalogo;

    public CatalogoController(CatalogoService catalogo) {
        this.catalogo = catalogo;
    }

    @GetMapping
    public List<CatalogoResponse> listar(@RequestParam(required = false) String q,
                                         @RequestParam(required = false) String genero) {
        return catalogo.listar(q, genero).stream().map(CatalogoResponse::de).toList();
    }

    @GetMapping("/{id}")
    public CatalogoResponse obtener(@PathVariable Long id) {
        return CatalogoResponse.de(catalogo.obtener(id));
    }
}
