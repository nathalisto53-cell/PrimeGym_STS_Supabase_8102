package com.primegym.form;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.*;
import java.math.*;
import com.primegym.entity.Rol;

public class SocioForm {
    @NotBlank
    private String tipoDocumento;
    @NotBlank @Size(max = 30)
    private String numeroDocumento;
    @NotBlank @Size(max = 100)
    private String nombres;
    @NotBlank @Size(max = 100)
    private String apellidos;
    @Size(max = 35)
    private String telefono;
    @Email @Size(max = 150)
    private String correo;
    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String value) { this.tipoDocumento = value; }
    public String getNumeroDocumento() { return numeroDocumento; }
    public void setNumeroDocumento(String value) { this.numeroDocumento = value; }
    public String getNombres() { return nombres; }
    public void setNombres(String value) { this.nombres = value; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String value) { this.apellidos = value; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String value) { this.telefono = value; }
    public String getCorreo() { return correo; }
    public void setCorreo(String value) { this.correo = value; }
}
