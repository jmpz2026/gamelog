package com.gamelog.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

/**
 * Juego en la biblioteca de un jugador (spec 002). Los datos del juego vienen del catálogo;
 * aquí solo se guarda la experiencia del jugador.
 */
@Entity
@Table(name = "biblioteca",
        uniqueConstraints = @UniqueConstraint(columnNames = {"jugador_id", "catalogo_id"}))
public class Juego {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jugador_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Jugador jugador;

    @ManyToOne(optional = false)
    @JoinColumn(name = "catalogo_id", nullable = false)
    private JuegoCatalogo catalogo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private Estado estado = Estado.PENDIENTE;

    @Column(name = "horas_jugadas", nullable = false)
    private int horasJugadas;

    private Integer puntuacion;

    @Column(length = 1000)
    private String resena;

    /** Portada propia del jugador; null = se usa la del catálogo. */
    @Column(name = "portada_url", length = 500)
    private String portadaUrl;

    @Column(name = "fecha_inicio")
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    protected Juego() {
    }

    public Juego(Jugador jugador, JuegoCatalogo catalogo) {
        this.jugador = jugador;
        this.catalogo = catalogo;
    }

    public Long getId() { return id; }
    public Jugador getJugador() { return jugador; }
    public JuegoCatalogo getCatalogo() { return catalogo; }

    // Datos fijos: se leen del catálogo y no tienen setter.
    public String getTitulo() { return catalogo.getTitulo(); }
    public String getPlataforma() { return catalogo.getPlataforma(); }
    public String getGenero() { return catalogo.getGenero(); }

    /** Portada que se muestra: la propia o, si no hay, la oficial del catálogo. */
    public String getPortadaVisible() { return portadaUrl != null ? portadaUrl : catalogo.getPortadaUrl(); }

    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public int getHorasJugadas() { return horasJugadas; }
    public void setHorasJugadas(int horasJugadas) { this.horasJugadas = horasJugadas; }
    public Integer getPuntuacion() { return puntuacion; }
    public void setPuntuacion(Integer puntuacion) { this.puntuacion = puntuacion; }
    public String getResena() { return resena; }
    public void setResena(String resena) { this.resena = resena; }
    public String getPortadaUrl() { return portadaUrl; }
    public void setPortadaUrl(String portadaUrl) { this.portadaUrl = portadaUrl; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }
}
