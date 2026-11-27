package com.primegym.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.*;

@Entity
@Table(name = "asistencias")
public class Asistencia {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull @ManyToOne(optional = false) @JoinColumn(name = "socio_id", nullable = false)
    private Socio socio;
    @NotNull @Column(nullable = false)
    private LocalDate fecha;
    @NotNull @Column(nullable = false)
    private LocalDateTime fechaHora;
    @Column(length = 300)
    private String observacion;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Socio getSocio() { return socio; }
    public void setSocio(Socio value) { this.socio = value; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate value) { this.fecha = value; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime value) { this.fechaHora = value; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String value) { this.observacion = value; }
}
