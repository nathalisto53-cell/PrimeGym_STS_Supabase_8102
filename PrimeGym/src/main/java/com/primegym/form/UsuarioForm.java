package com.primegym.form;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.*;
import java.math.*;
import com.primegym.entity.Rol;

public class UsuarioForm {
    @NotBlank @Size(min = 3, max = 60)
    private String username;
    private String password;
    @NotNull
    private Rol rol;
        private Long socioId;
        private Long entrenadorId;
    public String getUsername() { return username; }
    public void setUsername(String value) { this.username = value; }
    public String getPassword() { return password; }
    public void setPassword(String value) { this.password = value; }
    public Rol getRol() { return rol; }
    public void setRol(Rol value) { this.rol = value; }
    public Long getSocioId() { return socioId; }
    public void setSocioId(Long value) { this.socioId = value; }
    public Long getEntrenadorId() { return entrenadorId; }
    public void setEntrenadorId(Long value) { this.entrenadorId = value; }
}
