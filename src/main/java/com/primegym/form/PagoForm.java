package com.primegym.form;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.*;
import java.math.*;
import com.primegym.entity.Rol;

public class PagoForm {
    @NotNull
    private Long socioId;
        private Long membresiaId;
    @NotNull @DecimalMin("0.01")
    private BigDecimal importe;
    @NotBlank
    private String metodo;
        private String referencia;
        private String observacion;
    public Long getSocioId() { return socioId; }
    public void setSocioId(Long value) { this.socioId = value; }
    public Long getMembresiaId() { return membresiaId; }
    public void setMembresiaId(Long value) { this.membresiaId = value; }
    public BigDecimal getImporte() { return importe; }
    public void setImporte(BigDecimal value) { this.importe = value; }
    public String getMetodo() { return metodo; }
    public void setMetodo(String value) { this.metodo = value; }
    public String getReferencia() { return referencia; }
    public void setReferencia(String value) { this.referencia = value; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String value) { this.observacion = value; }
}
