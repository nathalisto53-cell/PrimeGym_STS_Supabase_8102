package com.primegym.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DashboardEstadisticasTest {

    @Test
    void normalizaPeriodosValidosYUsaDefectoSeguro() {
        assertEquals("30d", DashboardController.normalizarPeriodo("30d"));
        assertEquals("3m", DashboardController.normalizarPeriodo("3m"));
        assertEquals("6m", DashboardController.normalizarPeriodo("6m"));
        assertEquals("12m", DashboardController.normalizarPeriodo("12m"));
        assertEquals("6m", DashboardController.normalizarPeriodo("invalido"));
        assertEquals("6m", DashboardController.normalizarPeriodo(null));
    }

    @Test
    void calculaFechasDeInicioCorrectasSegunPeriodo() {
        LocalDate hoy = LocalDate.of(2026, 11, 26);
        assertEquals(LocalDate.of(2026, 10, 28), DashboardController.fechaInicioPeriodo("30d", hoy));
        assertEquals(LocalDate.of(2026, 9, 1), DashboardController.fechaInicioPeriodo("3m", hoy));
        assertEquals(LocalDate.of(2026, 6, 1), DashboardController.fechaInicioPeriodo("6m", hoy));
        assertEquals(LocalDate.of(2025, 12, 1), DashboardController.fechaInicioPeriodo("12m", hoy));
    }

    @Test
    void calculaCantidadDeMesesParaSeriesSinOmitirCeros() {
        assertEquals(2, DashboardController.cantidadMeses("30d"));
        assertEquals(3, DashboardController.cantidadMeses("3m"));
        assertEquals(6, DashboardController.cantidadMeses("6m"));
        assertEquals(12, DashboardController.cantidadMeses("12m"));
    }
}
