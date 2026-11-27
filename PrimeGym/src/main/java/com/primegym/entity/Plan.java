package com.primegym.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.*;

@Entity
@Table(name = "planes")
public class Plan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Column(nullable = false, unique = true, length = 100)
    private String nombre;
    @Column(length = 500)
    private String descripcion;
    @Min(1) @Column(nullable = false)
    private int duracionDias;
    @NotNull @DecimalMin("0.00") @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;
    @Column(nullable = false)
    private boolean activo;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public String getNombre() { return nombre; }
    public void setNombre(String value) { this.nombre = value; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String value) { this.descripcion = value; }
    public int getDuracionDias() { return duracionDias; }
    public void setDuracionDias(int value) { this.duracionDias = value; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal value) { this.precio = value; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean value) { this.activo = value; }
}
