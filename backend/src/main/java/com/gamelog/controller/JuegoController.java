package com.gamelog.controller;

import com.gamelog.dto.JuegoUpdateRequest;
import com.gamelog.dto.JuegoResponse;
import com.gamelog.service.JuegoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/juegos")
public class JuegoController {

    private final JuegoService juegos;

    public JuegoController(JuegoService juegos) {
        this.juegos = juegos;
    }

    @GetMapping("/{id}")
    public JuegoResponse obtener(@PathVariable Long id) {
        return JuegoResponse.de(juegos.obtener(id));
    }

    @PutMapping("/{id}")
    public JuegoResponse actualizar(@PathVariable Long id, @Valid @RequestBody JuegoUpdateRequest req) {
        return JuegoResponse.de(juegos.actualizar(id, req));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable Long id) {
        juegos.borrar(id);
    }
}
