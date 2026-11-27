package com.primegym.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.*;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Column(nullable = false, unique = true, length = 60)
    private String username;
    @NotBlank @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private Rol rol;
    @Column(name = "activo", nullable = false)
    private boolean enabled;
    @ManyToOne @JoinColumn(name = "socio_id")
    private Socio socio;
    @ManyToOne @JoinColumn(name = "entrenador_id")
    private Entrenador entrenador;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public String getUsername() { return username; }
    public void setUsername(String value) { this.username = value; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String value) { this.passwordHash = value; }
    public Rol getRol() { return rol; }
    public void setRol(Rol value) { this.rol = value; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean value) { this.enabled = value; }
    public Socio getSocio() { return socio; }
    public void setSocio(Socio value) { this.socio = value; }
    public Entrenador getEntrenador() { return entrenador; }
    public void setEntrenador(Entrenador value) { this.entrenador = value; }
}
