package com.primegym.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.*;

@Entity
@Table(name = "asignaciones_rutina")
public class AsignacionRutina {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull @ManyToOne(optional = false) @JoinColumn(name = "rutina_id", nullable = false)
    private Rutina rutina;
    @NotNull @ManyToOne(optional = false) @JoinColumn(name = "socio_id", nullable = false)
    private Socio socio;
    @NotNull @Column(nullable = false)
    private LocalDate fechaAsignacion;
    @Column
    private LocalDate fechaFin;
    @Column(nullable = false)
    private boolean activo;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Rutina getRutina() { return rutina; }
    public void setRutina(Rutina value) { this.rutina = value; }
    public Socio getSocio() { return socio; }
    public void setSocio(Socio value) { this.socio = value; }
    public LocalDate getFechaAsignacion() { return fechaAsignacion; }
    public void setFechaAsignacion(LocalDate value) { this.fechaAsignacion = value; }
    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate value) { this.fechaFin = value; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean value) { this.activo = value; }
}
