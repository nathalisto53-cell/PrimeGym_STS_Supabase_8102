package com.primegym.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Entity
@Table(name = "sesiones_entrenamiento")
public class SesionEntrenamiento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull @ManyToOne(optional = false) @JoinColumn(name = "asignacion_rutina_id", nullable = false)
    private AsignacionRutina asignacionRutina;

    @NotNull @ManyToOne(optional = false) @JoinColumn(name = "socio_id", nullable = false)
    private Socio socio;

    @NotNull @Column(name = "fecha_realizacion", nullable = false)
    private LocalDate fechaRealizacion;

    @NotBlank @Column(nullable = false, length = 20)
    private String estado = "COMPLETADA";

    @Column(length = 400)
    private String observaciones;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public AsignacionRutina getAsignacionRutina() { return asignacionRutina; }
    public void setAsignacionRutina(AsignacionRutina value) { this.asignacionRutina = value; }
    public Socio getSocio() { return socio; }
    public void setSocio(Socio value) { this.socio = value; }
    public LocalDate getFechaRealizacion() { return fechaRealizacion; }
    public void setFechaRealizacion(LocalDate value) { this.fechaRealizacion = value; }
    public String getEstado() { return estado; }
    public void setEstado(String value) { this.estado = value; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String value) { this.observaciones = value; }
}
