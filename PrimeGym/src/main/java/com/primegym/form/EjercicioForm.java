package com.primegym.form;

import jakarta.validation.constraints.*;

public class EjercicioForm {
    private Long catalogoId;

    @Size(max = 150)
    private String nombreEjercicio;

    @Size(max = 80)
    private String grupoMuscular;

    @Size(max = 300)
    private String imagenUrl;

    @Size(max = 300)
    private String videoUrl;

    @Size(max = 1000)
    private String instrucciones;

    @NotNull @Min(1)
    private Integer series;

    @NotNull @Min(1)
    private Integer repeticiones;

    @Min(0)
    private Integer descansoSegundos;

    @Size(max = 300)
    private String observaciones;

    public Long getCatalogoId() { return catalogoId; }
    public void setCatalogoId(Long value) { this.catalogoId = value; }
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
    public Integer getSeries() { return series; }
    public void setSeries(Integer value) { this.series = value; }
    public Integer getRepeticiones() { return repeticiones; }
    public void setRepeticiones(Integer value) { this.repeticiones = value; }
    public Integer getDescansoSegundos() { return descansoSegundos; }
    public void setDescansoSegundos(Integer value) { this.descansoSegundos = value; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String value) { this.observaciones = value; }
}
