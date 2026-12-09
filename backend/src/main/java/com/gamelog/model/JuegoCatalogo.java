package com.gamelog.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Juego del catálogo común (spec 002). Sus datos no los cambia el jugador. */
@Entity
@Table(name = "catalogo_juego")
public class JuegoCatalogo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String titulo;

    /** Plataformas donde salió el juego, p. ej. "PC / Switch / PS4". */
    @Column(nullable = false, length = 60)
    private String plataforma;

    @Column(nullable = false, length = 40)
    private String genero;

    @Column(nullable = false)
    private int anio;

    @Column(name = "portada_url", length = 500)
    private String portadaUrl;

    protected JuegoCatalogo() {
    }

    public JuegoCatalogo(String titulo, String plataforma, String genero, int anio, String portadaUrl) {
        this.titulo = titulo;
        this.plataforma = plataforma;
        this.genero = genero;
        this.anio = anio;
        this.portadaUrl = portadaUrl;
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getPlataforma() { return plataforma; }
    public String getGenero() { return genero; }
    public int getAnio() { return anio; }
    public String getPortadaUrl() { return portadaUrl; }
}
