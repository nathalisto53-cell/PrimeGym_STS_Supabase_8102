package com.primegym.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "objetivos_fisicos")
public class ObjetivoFisico {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull @ManyToOne(optional = false) @JoinColumn(name = "socio_id", nullable = false)
    private Socio socio;

    @NotNull @Enumerated(EnumType.STRING) @Column(name = "tipo_objetivo", nullable = false, length = 60)
    private TipoObjetivo tipoObjetivo;

    @Column(length = 500)
    private String descripcion;

    @Column(name = "valor_objetivo", precision = 8, scale = 2)
    private BigDecimal valorObjetivo;

    @Column(length = 30)
    private String unidad;

    @NotNull @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @NotBlank @Column(nullable = false, length = 20)
    private String estado = "ACTIVO";

    @Column(name = "compartir_con_entrenador", nullable = false)
    private boolean compartirConEntrenador = true;

    @Min(1) @Column(name = "sesiones_programadas_mes", nullable = false)
    private int sesionesProgramadasMes = 12;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Socio getSocio() { return socio; }
    public void setSocio(Socio value) { this.socio = value; }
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
    public String getEstado() { return estado; }
    public void setEstado(String value) { this.estado = value; }
    public boolean isCompartirConEntrenador() { return compartirConEntrenador; }
    public void setCompartirConEntrenador(boolean value) { this.compartirConEntrenador = value; }
    public int getSesionesProgramadasMes() { return sesionesProgramadasMes; }
    public void setSesionesProgramadasMes(int value) { this.sesionesProgramadasMes = value; }
}
