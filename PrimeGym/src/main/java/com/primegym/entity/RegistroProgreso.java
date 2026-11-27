package com.primegym.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "registros_progreso")
public class RegistroProgreso {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull @ManyToOne(optional = false) @JoinColumn(name = "socio_id", nullable = false)
    private Socio socio;

    @NotNull @Column(name = "fecha_registro", nullable = false)
    private LocalDate fechaRegistro;

    @NotBlank @Column(name = "tipo_control", nullable = false, length = 20)
    private String tipoControl = "TRIMESTRAL";

    @DecimalMin("0.01") @Column(name = "peso_kg", precision = 6, scale = 2)
    private BigDecimal pesoKg;

    @DecimalMin("0.1") @Column(name = "estatura_cm", precision = 5, scale = 1)
    private BigDecimal estaturaCm;

    @DecimalMin("0.1") @Column(name = "cintura_cm", precision = 5, scale = 1)
    private BigDecimal cinturaCm;

    @DecimalMin("0.1") @Column(name = "cadera_cm", precision = 5, scale = 1)
    private BigDecimal caderaCm;

    @DecimalMin("0.1") @Column(name = "pecho_cm", precision = 5, scale = 1)
    private BigDecimal pechoCm;

    @DecimalMin("0.1") @Column(name = "brazo_cm", precision = 5, scale = 1)
    private BigDecimal brazoCm;

    @DecimalMin("0.1") @Column(name = "muslo_cm", precision = 5, scale = 1)
    private BigDecimal musloCm;

    @Column(length = 500)
    private String observaciones;

    @Column(name = "observacion_entrenador", length = 500)
    private String observacionEntrenador;

    @Column(name = "fecha_correccion")
    private LocalDateTime fechaCorreccion;

    @Column(name = "motivo_correccion", length = 250)
    private String motivoCorreccion;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Socio getSocio() { return socio; }
    public void setSocio(Socio value) { this.socio = value; }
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
    public String getObservacionEntrenador() { return observacionEntrenador; }
    public void setObservacionEntrenador(String value) { this.observacionEntrenador = value; }
    public LocalDateTime getFechaCorreccion() { return fechaCorreccion; }
    public void setFechaCorreccion(LocalDateTime value) { this.fechaCorreccion = value; }
    public String getMotivoCorreccion() { return motivoCorreccion; }
    public void setMotivoCorreccion(String value) { this.motivoCorreccion = value; }

    public LocalDate calcularProximoControlTrimestral() {
        return fechaRegistro == null ? null : fechaRegistro.plusMonths(3);
    }

    public static BigDecimal diferencia(BigDecimal actual, BigDecimal referencia) {
        if (actual == null || referencia == null) return null;
        return actual.subtract(referencia);
    }
}
