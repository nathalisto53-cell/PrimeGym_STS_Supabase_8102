package com.primegym.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "ejercicios_catalogo")
public class EjercicioCatalogo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Column(nullable = false, unique = true, length = 150)
    private String nombre;

    @NotBlank @Column(name = "grupo_muscular", nullable = false, length = 80)
    private String grupoMuscular;

    @Column(name = "imagen_url", length = 300)
    private String imagenUrl;

    @Column(name = "video_url", length = 300)
    private String videoUrl;

    @Column(length = 1000)
    private String instrucciones;

    @Min(0) @Column(name = "descanso_sugerido_segundos", nullable = false)
    private int descansoSugeridoSegundos = 60;

    @Column(nullable = false)
    private boolean activo = true;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public String getNombre() { return nombre; }
    public void setNombre(String value) { this.nombre = value; }
    public String getGrupoMuscular() { return grupoMuscular; }
    public void setGrupoMuscular(String value) { this.grupoMuscular = value; }
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String value) { this.imagenUrl = value; }
    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String value) { this.videoUrl = value; }
    public String getInstrucciones() { return instrucciones; }
    public void setInstrucciones(String value) { this.instrucciones = value; }
    public int getDescansoSugeridoSegundos() { return descansoSugeridoSegundos; }
    public void setDescansoSugeridoSegundos(int value) { this.descansoSugeridoSegundos = value; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean value) { this.activo = value; }
}
