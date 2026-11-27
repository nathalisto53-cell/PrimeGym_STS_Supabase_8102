package com.primegym.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "rendimiento_ejercicios")
public class RendimientoEjercicio {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull @ManyToOne(optional = false) @JoinColumn(name = "sesion_id", nullable = false)
    private SesionEntrenamiento sesion;

    @ManyToOne @JoinColumn(name = "ejercicio_rutina_id")
    private EjercicioRutina ejercicioRutina;

    @NotBlank @Column(name = "nombre_ejercicio", nullable = false, length = 150)
    private String nombreEjercicio;

    @Min(1) @Column(name = "series_realizadas", nullable = false)
    private int seriesRealizadas;

    @Min(1) @Column(name = "repeticiones_realizadas", nullable = false)
    private int repeticionesRealizadas;

    // Carga levantada en el ejercicio (kg), independiente del peso corporal del socio.
    @DecimalMin("0.00") @Column(name = "carga_kg", precision = 6, scale = 2)
    private BigDecimal cargaKg;

    @Column(length = 300)
    private String observaciones;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public SesionEntrenamiento getSesion() { return sesion; }
    public void setSesion(SesionEntrenamiento value) { this.sesion = value; }
    public EjercicioRutina getEjercicioRutina() { return ejercicioRutina; }
    public void setEjercicioRutina(EjercicioRutina value) { this.ejercicioRutina = value; }
    public String getNombreEjercicio() { return nombreEjercicio; }
    public void setNombreEjercicio(String value) { this.nombreEjercicio = value; }
    public int getSeriesRealizadas() { return seriesRealizadas; }
    public void setSeriesRealizadas(int value) { this.seriesRealizadas = value; }
    public int getRepeticionesRealizadas() { return repeticionesRealizadas; }
    public void setRepeticionesRealizadas(int value) { this.repeticionesRealizadas = value; }
    public BigDecimal getCargaKg() { return cargaKg; }
    public void setCargaKg(BigDecimal value) { this.cargaKg = value; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String value) { this.observaciones = value; }
}
