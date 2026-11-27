package com.primegym.entity;

import static org.junit.jupiter.api.Assertions.*;

import com.primegym.form.RegistroProgresoForm;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class EvolucionCalculoTest {

    @Test
    void calculaProximoControlSumandoTresMesesCalendario() {
        RegistroProgreso r = new RegistroProgreso();
        r.setFechaRegistro(LocalDate.of(2026, 2, 26));
        assertEquals(LocalDate.of(2026, 5, 26), r.calcularProximoControlTrimestral());

        RegistroProgreso finDeMes = new RegistroProgreso();
        finDeMes.setFechaRegistro(LocalDate.of(2026, 11, 30));
        assertEquals(LocalDate.of(2027, 2, 28), finDeMes.calcularProximoControlTrimestral());
    }

    @Test
    void calculaDiferenciasYResisteValoresOpcionalesNulos() {
        assertEquals(new BigDecimal("2.60"),
            RegistroProgreso.diferencia(new BigDecimal("66.80"), new BigDecimal("64.20")));
        assertEquals(new BigDecimal("-1.5"),
            RegistroProgreso.diferencia(new BigDecimal("74.5"), new BigDecimal("76.0")));
        assertNull(RegistroProgreso.diferencia(null, new BigDecimal("70.0")));
        assertNull(RegistroProgreso.diferencia(new BigDecimal("70.0"), null));
    }

    @Test
    void formularioPermiteMedidasVoluntariasPeroExigeAlMenosUna() {
        RegistroProgresoForm vacio = new RegistroProgresoForm();
        assertFalse(vacio.tieneAlgunaMedida());

        RegistroProgresoForm soloCintura = new RegistroProgresoForm();
        soloCintura.setCinturaCm(new BigDecimal("75.0"));
        assertTrue(soloCintura.tieneAlgunaMedida());

        RegistroProgresoForm soloPeso = new RegistroProgresoForm();
        soloPeso.setPesoKg(new BigDecimal("68.50"));
        assertTrue(soloPeso.tieneAlgunaMedida());
    }
}
