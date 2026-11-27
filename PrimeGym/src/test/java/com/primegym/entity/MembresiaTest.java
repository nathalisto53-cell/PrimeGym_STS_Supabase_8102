package com.primegym.entity;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MembresiaTest {
    @Test void membresiaVigenteConFechaActual() {
        Membresia m = new Membresia();
        m.setEstado("ACTIVA");
        m.setFechaInicio(LocalDate.now().minusDays(2));
        m.setFechaVencimiento(LocalDate.now().plusDays(2));
        assertTrue(m.isVigente());
        assertEquals("VIGENTE", m.getEstadoCalculado());
    }

    @Test void membresiaVencidaNoSePresentaComoVigente() {
        Membresia m = new Membresia();
        m.setEstado("ACTIVA");
        m.setFechaInicio(LocalDate.now().minusDays(30));
        m.setFechaVencimiento(LocalDate.now().minusDays(1));
        assertFalse(m.isVigente());
        assertEquals("VENCIDA", m.getEstadoCalculado());
    }

    @Test void membresiaCanceladaNoPuedeEstarVigente() {
        Membresia m = new Membresia();
        m.setEstado("CANCELADA");
        m.setFechaInicio(LocalDate.now().minusDays(1));
        m.setFechaVencimiento(LocalDate.now().plusDays(100));
        assertFalse(m.isVigente());
        assertEquals("CANCELADA", m.getEstadoCalculado());
    }
}
