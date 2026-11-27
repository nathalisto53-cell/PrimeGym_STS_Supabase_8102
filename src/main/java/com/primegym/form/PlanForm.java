package com.primegym.form;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.*;
import java.math.*;
import com.primegym.entity.Rol;

public class PlanForm {
    @NotBlank
    private String nombre;
        private String descripcion;
    @NotNull @Min(1)
    private Integer duracionDias;
    @NotNull @DecimalMin("0.00")
    private BigDecimal precio;
    public String getNombre() { return nombre; }
    public void setNombre(String value) { this.nombre = value; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String value) { this.descripcion = value; }
    public Integer getDuracionDias() { return duracionDias; }
    public void setDuracionDias(Integer value) { this.duracionDias = value; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal value) { this.precio = value; }
}
