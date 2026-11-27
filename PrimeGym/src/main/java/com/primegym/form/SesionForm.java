package com.primegym.form;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class SesionForm {
    @NotNull
    private Long asignacionRutinaId;

    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaRealizacion = LocalDate.now();

    @NotBlank
    private String estado = "COMPLETADA";

    @Size(max = 400)
    private String observaciones;

    // Registro opcional de rendimiento en un ejercicio clave durante la sesion
    private Long ejercicioRutinaId;

    @Size(max = 150)
    private String nombreEjercicio;

    @Min(1)
    private Integer seriesRealizadas;

    @Min(1)
    private Integer repeticionesRealizadas;

    @DecimalMin("0.00")
    private BigDecimal cargaKg;

    @Size(max = 300)
    private String obsEjercicio;

    public Long getAsignacionRutinaId() { return asignacionRutinaId; }
    public void setAsignacionRutinaId(Long value) { this.asignacionRutinaId = value; }
    public LocalDate getFechaRealizacion() { return fechaRealizacion; }
    public void setFechaRealizacion(LocalDate value) { this.fechaRealizacion = value; }
    public String getEstado() { return estado; }
    public void setEstado(String value) { this.estado = value; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String value) { this.observaciones = value; }
    public Long getEjercicioRutinaId() { return ejercicioRutinaId; }
    public void setEjercicioRutinaId(Long value) { this.ejercicioRutinaId = value; }
    public String getNombreEjercicio() { return nombreEjercicio; }
    public void setNombreEjercicio(String value) { this.nombreEjercicio = value; }
    public Integer getSeriesRealizadas() { return seriesRealizadas; }
    public void setSeriesRealizadas(Integer value) { this.seriesRealizadas = value; }
    public Integer getRepeticionesRealizadas() { return repeticionesRealizadas; }
    public void setRepeticionesRealizadas(Integer value) { this.repeticionesRealizadas = value; }
    public BigDecimal getCargaKg() { return cargaKg; }
    public void setCargaKg(BigDecimal value) { this.cargaKg = value; }
    public String getObsEjercicio() { return obsEjercicio; }
    public void setObsEjercicio(String value) { this.obsEjercicio = value; }
}
