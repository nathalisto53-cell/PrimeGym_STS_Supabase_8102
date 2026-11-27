package com.primegym.form;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.*;
import java.math.*;
import com.primegym.entity.Rol;

public class RutinaForm {
        private Long entrenadorId;
    @NotBlank
    private String nombre;
        private String descripcion;
    public Long getEntrenadorId() { return entrenadorId; }
    public void setEntrenadorId(Long value) { this.entrenadorId = value; }
    public String getNombre() { return nombre; }
    public void setNombre(String value) { this.nombre = value; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String value) { this.descripcion = value; }
}
