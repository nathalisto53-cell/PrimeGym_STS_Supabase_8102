package com.primegym.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.*;

@Entity
@Table(name = "entrenadores")
public class Entrenador {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Column(nullable = false, length = 100)
    private String nombres;
    @NotBlank @Column(nullable = false, length = 100)
    private String apellidos;
    @Column(length = 100)
    private String especialidad;
    @Column(length = 35)
    private String telefono;
    @Email @Column(length = 150)
    private String correo;
    @Column(nullable = false)
    private boolean activo;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public String getNombres() { return nombres; }
    public void setNombres(String value) { this.nombres = value; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String value) { this.apellidos = value; }
    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String value) { this.especialidad = value; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String value) { this.telefono = value; }
    public String getCorreo() { return correo; }
    public void setCorreo(String value) { this.correo = value; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean value) { this.activo = value; }
    public String getNombreCompleto() { return (nombres == null ? "" : nombres) + " " + (apellidos == null ? "" : apellidos); }
}
