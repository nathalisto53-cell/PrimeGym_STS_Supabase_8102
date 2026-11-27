package com.primegym.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.*;

@Entity
@Table(name = "rutinas")
public class Rutina {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull @ManyToOne(optional = false) @JoinColumn(name = "entrenador_id", nullable = false)
    private Entrenador entrenador;
    @NotBlank @Column(nullable = false, length = 120)
    private String nombre;
    @Column(length = 800)
    private String descripcion;
    @NotNull @Column(nullable = false)
    private LocalDate fechaCreacion;
    @Column(nullable = false)
    private boolean activo;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Entrenador getEntrenador() { return entrenador; }
    public void setEntrenador(Entrenador value) { this.entrenador = value; }
    public String getNombre() { return nombre; }
    public void setNombre(String value) { this.nombre = value; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String value) { this.descripcion = value; }
    public LocalDate getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDate value) { this.fechaCreacion = value; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean value) { this.activo = value; }
}
