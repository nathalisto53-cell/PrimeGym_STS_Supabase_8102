package com.primegym.form;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.*;
import java.math.*;
import com.primegym.entity.Rol;

public class AsistenciaForm {
    @NotNull
    private Long socioId;
        private String observacion;
    public Long getSocioId() { return socioId; }
    public void setSocioId(Long value) { this.socioId = value; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String value) { this.observacion = value; }
}
