package com.primegym.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.*;

@Entity
@Table(name = "membresias")
public class Membresia {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull @ManyToOne(optional = false) @JoinColumn(name = "socio_id", nullable = false)
    private Socio socio;
    @NotNull @ManyToOne(optional = false) @JoinColumn(name = "plan_id", nullable = false)
    private Plan plan;
    @NotNull @Column(nullable = false)
    private LocalDate fechaInicio;
    @NotNull @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaVencimiento;
    @NotBlank @Column(nullable = false, length = 20)
    private String estado;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Socio getSocio() { return socio; }
    public void setSocio(Socio value) { this.socio = value; }
    public Plan getPlan() { return plan; }
    public void setPlan(Plan value) { this.plan = value; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate value) { this.fechaInicio = value; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate value) { this.fechaVencimiento = value; }
    public String getEstado() { return estado; }
    public void setEstado(String value) { this.estado = value; }
    public boolean isVigente() {
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Bogota"));
        return !"CANCELADA".equals(estado) && fechaInicio != null && fechaVencimiento != null
            && !hoy.isBefore(fechaInicio) && !hoy.isAfter(fechaVencimiento);
    }
    public String getEstadoCalculado() {
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Bogota"));
        if ("CANCELADA".equals(estado)) return "CANCELADA";
        if (fechaInicio == null || fechaVencimiento == null) return "INDEFINIDA";
        if (hoy.isBefore(fechaInicio)) return "PROGRAMADA";
        return isVigente() ? "VIGENTE" : "VENCIDA";
    }
    public boolean isRenovable() {
        if ("CANCELADA".equals(estado) || fechaVencimiento == null) return false;
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Bogota"));
        return fechaVencimiento.isBefore(hoy) || !fechaVencimiento.isAfter(hoy.plusDays(7));
    }
}
