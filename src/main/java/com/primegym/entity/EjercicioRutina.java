package com.primegym.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "ejercicios_rutina")
public class EjercicioRutina {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull @ManyToOne(optional = false) @JoinColumn(name = "rutina_id", nullable = false)
    private Rutina rutina;

    @ManyToOne @JoinColumn(name = "catalogo_id")
    private EjercicioCatalogo catalogo;

    @NotBlank @Column(nullable = false, length = 150)
    private String nombreEjercicio;

    @Column(name = "grupo_muscular", length = 80)
    private String grupoMuscular;

    @Column(name = "imagen_url", length = 300)
    private String imagenUrl;

    @Column(name = "video_url", length = 300)
    private String videoUrl;

    @Column(length = 1000)
    private String instrucciones;

    @Min(1) @Column(nullable = false)
    private int series;

    @Min(1) @Column(nullable = false)
    private int repeticiones;

    @Min(0) @Column(name = "descanso_segundos")
    private Integer descansoSegundos;

    @Column(length = 300)
    private String observaciones;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Rutina getRutina() { return rutina; }
    public void setRutina(Rutina value) { this.rutina = value; }
    public EjercicioCatalogo getCatalogo() { return catalogo; }
    public void setCatalogo(EjercicioCatalogo value) { this.catalogo = value; }
    public String getNombreEjercicio() { return nombreEjercicio; }
    public void setNombreEjercicio(String value) { this.nombreEjercicio = value; }
    public String getGrupoMuscular() { return grupoMuscular; }
    public void setGrupoMuscular(String value) { this.grupoMuscular = value; }
    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String value) { this.imagenUrl = value; }
    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String value) { this.videoUrl = value; }
    public String getInstrucciones() { return instrucciones; }
    public void setInstrucciones(String value) { this.instrucciones = value; }
    public int getSeries() { return series; }
    public void setSeries(int value) { this.series = value; }
    public int getRepeticiones() { return repeticiones; }
    public void setRepeticiones(int value) { this.repeticiones = value; }
    public Integer getDescansoSegundos() { return descansoSegundos; }
    public void setDescansoSegundos(Integer value) { this.descansoSegundos = value; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String value) { this.observaciones = value; }

    public String getGrupoMuscularEfectivo() {
        if (grupoMuscular != null && !grupoMuscular.isBlank()) return grupoMuscular;
        return catalogo != null && catalogo.getGrupoMuscular() != null ? catalogo.getGrupoMuscular() : "General";
    }

    public String getImagenUrlEfectiva() {
        if (imagenUrl != null && !imagenUrl.isBlank()) return imagenUrl;
        return catalogo != null && catalogo.getImagenUrl() != null && !catalogo.getImagenUrl().isBlank() ? catalogo.getImagenUrl() : null;
    }

    public String getVideoUrlEfectiva() {
        if (videoUrl != null && !videoUrl.isBlank()) return videoUrl;
        return catalogo != null && catalogo.getVideoUrl() != null && !catalogo.getVideoUrl().isBlank() ? catalogo.getVideoUrl() : null;
    }

    public String getInstruccionesEfectivas() {
        if (instrucciones != null && !instrucciones.isBlank()) return instrucciones;
        return catalogo != null && catalogo.getInstrucciones() != null && !catalogo.getInstrucciones().isBlank() ? catalogo.getInstrucciones() : null;
    }

    public Integer getDescansoEfectivo() {
        if (descansoSegundos != null) return descansoSegundos;
        return catalogo != null ? catalogo.getDescansoSugeridoSegundos() : null;
    }
}
