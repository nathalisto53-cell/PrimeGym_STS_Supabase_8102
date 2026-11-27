package com.primegym.form;

import com.primegym.entity.TipoObjetivo;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class ObjetivoForm {
    @NotNull
    private TipoObjetivo tipoObjetivo;

    @Size(max = 500)
    private String descripcion;

    @DecimalMin("0.01")
    private BigDecimal valorObjetivo;

    @Size(max = 30)
    private String unidad;

    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaInicio = LocalDate.now();

    private boolean compartirConEntrenador = true;

    @NotNull @Min(1) @Max(60)
    private Integer sesionesProgramadasMes = 12;

    public TipoObjetivo getTipoObjetivo() { return tipoObjetivo; }
    public void setTipoObjetivo(TipoObjetivo value) { this.tipoObjetivo = value; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String value) { this.descripcion = value; }
    public BigDecimal getValorObjetivo() { return valorObjetivo; }
    public void setValorObjetivo(BigDecimal value) { this.valorObjetivo = value; }
    public String getUnidad() { return unidad; }
    public void setUnidad(String value) { this.unidad = value; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate value) { this.fechaInicio = value; }
    public boolean isCompartirConEntrenador() { return compartirConEntrenador; }
    public void setCompartirConEntrenador(boolean value) { this.compartirConEntrenador = value; }
    public Integer getSesionesProgramadasMes() { return sesionesProgramadasMes; }
    public void setSesionesProgramadasMes(Integer value) { this.sesionesProgramadasMes = value; }
}
