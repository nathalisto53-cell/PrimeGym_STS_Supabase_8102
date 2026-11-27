package com.primegym.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.*;

@Entity
@Table(name = "pagos")
public class Pago {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull @ManyToOne(optional = false) @JoinColumn(name = "socio_id", nullable = false)
    private Socio socio;
    @ManyToOne @JoinColumn(name = "membresia_id")
    private Membresia membresia;
    @NotNull @Column(nullable = false)
    private LocalDate fechaPago;
    @NotNull @DecimalMin("0.01") @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal importe;
    @NotBlank @Column(nullable = false, length = 40)
    private String metodo;
    @Column(length = 100)
    private String referencia;
    @Column(length = 300)
    private String observacion;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Socio getSocio() { return socio; }
    public void setSocio(Socio value) { this.socio = value; }
    public Membresia getMembresia() { return membresia; }
    public void setMembresia(Membresia value) { this.membresia = value; }
    public LocalDate getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDate value) { this.fechaPago = value; }
    public BigDecimal getImporte() { return importe; }
    public void setImporte(BigDecimal value) { this.importe = value; }
    public String getMetodo() { return metodo; }
    public void setMetodo(String value) { this.metodo = value; }
    public String getReferencia() { return referencia; }
    public void setReferencia(String value) { this.referencia = value; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String value) { this.observacion = value; }
}
