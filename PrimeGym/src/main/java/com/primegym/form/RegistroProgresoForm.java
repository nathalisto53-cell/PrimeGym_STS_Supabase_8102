package com.primegym.form;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class RegistroProgresoForm {
    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaRegistro = LocalDate.now();

    @NotBlank
    private String tipoControl = "TRIMESTRAL";

    @DecimalMin("0.01")
    private BigDecimal pesoKg;

    @DecimalMin("0.1")
    private BigDecimal estaturaCm;

    @DecimalMin("0.1")
    private BigDecimal cinturaCm;

    @DecimalMin("0.1")
    private BigDecimal caderaCm;

    @DecimalMin("0.1")
    private BigDecimal pechoCm;

    @DecimalMin("0.1")
    private BigDecimal brazoCm;

    @DecimalMin("0.1")
    private BigDecimal musloCm;

    @Size(max = 500)
    private String observaciones;

    @Size(max = 250)
    private String motivoCorreccion;

    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate value) { this.fechaRegistro = value; }
    public String getTipoControl() { return tipoControl; }
    public void setTipoControl(String value) { this.tipoControl = value; }
    public BigDecimal getPesoKg() { return pesoKg; }
    public void setPesoKg(BigDecimal value) { this.pesoKg = value; }
    public BigDecimal getEstaturaCm() { return estaturaCm; }
    public void setEstaturaCm(BigDecimal value) { this.estaturaCm = value; }
    public BigDecimal getCinturaCm() { return cinturaCm; }
    public void setCinturaCm(BigDecimal value) { this.cinturaCm = value; }
    public BigDecimal getCaderaCm() { return caderaCm; }
    public void setCaderaCm(BigDecimal value) { this.caderaCm = value; }
    public BigDecimal getPechoCm() { return pechoCm; }
    public void setPechoCm(BigDecimal value) { this.pechoCm = value; }
    public BigDecimal getBrazoCm() { return brazoCm; }
    public void setBrazoCm(BigDecimal value) { this.brazoCm = value; }
    public BigDecimal getMusloCm() { return musloCm; }
    public void setMusloCm(BigDecimal value) { this.musloCm = value; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String value) { this.observaciones = value; }
    public String getMotivoCorreccion() { return motivoCorreccion; }
    public void setMotivoCorreccion(String value) { this.motivoCorreccion = value; }

    public boolean tieneAlgunaMedida() {
        return pesoKg != null || estaturaCm != null || cinturaCm != null
            || caderaCm != null || pechoCm != null || brazoCm != null || musloCm != null;
    }
}
