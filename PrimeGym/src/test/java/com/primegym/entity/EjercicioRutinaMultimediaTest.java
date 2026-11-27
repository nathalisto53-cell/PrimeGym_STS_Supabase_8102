package com.primegym.entity;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class EjercicioRutinaMultimediaTest {

    @Test
    void heredaDatosDelCatalogoCuandoNoSeSobrescriben() {
        EjercicioCatalogo cat = new EjercicioCatalogo();
        cat.setNombre("Sentadilla");
        cat.setGrupoMuscular("Piernas y glúteos");
        cat.setImagenUrl("/img/rutina_sentadilla.jpg");
        cat.setVideoUrl(null);
        cat.setInstrucciones("Espalda neutra y descenso controlado.");
        cat.setDescansoSugeridoSegundos(90);

        EjercicioRutina er = new EjercicioRutina();
        er.setCatalogo(cat);
        er.setNombreEjercicio("Sentadilla");
        er.setSeries(4);
        er.setRepeticiones(10);

        assertEquals("Piernas y glúteos", er.getGrupoMuscularEfectivo());
        assertEquals("/img/rutina_sentadilla.jpg", er.getImagenUrlEfectiva());
        assertNull(er.getVideoUrlEfectiva());
        assertEquals("Espalda neutra y descenso controlado.", er.getInstruccionesEfectivas());
        assertEquals(90, er.getDescansoEfectivo());
    }

    @Test
    void priorizaValoresPropiosDeLaRutinaYSoportaMultimediaAusente() {
        EjercicioCatalogo cat = new EjercicioCatalogo();
        cat.setNombre("Plancha abdominal");
        cat.setGrupoMuscular("Core");
        cat.setImagenUrl("/img/rutina_plancha.webp");
        cat.setDescansoSugeridoSegundos(45);

        EjercicioRutina er = new EjercicioRutina();
        er.setCatalogo(cat);
        er.setNombreEjercicio("Plancha isométrica");
        er.setGrupoMuscular("Core avanzado");
        er.setVideoUrl("/video/plancha.mp4");
        er.setDescansoSegundos(60);

        assertEquals("Core avanzado", er.getGrupoMuscularEfectivo());
        assertEquals("/img/rutina_plancha.webp", er.getImagenUrlEfectiva());
        assertEquals("/video/plancha.mp4", er.getVideoUrlEfectiva());
        assertEquals(60, er.getDescansoEfectivo());

        EjercicioRutina sinCatalogo = new EjercicioRutina();
        sinCatalogo.setNombreEjercicio("Estiramiento libre");
        assertEquals("General", sinCatalogo.getGrupoMuscularEfectivo());
        assertNull(sinCatalogo.getImagenUrlEfectiva());
        assertNull(sinCatalogo.getVideoUrlEfectiva());
        assertNull(sinCatalogo.getInstruccionesEfectivas());
        assertNull(sinCatalogo.getDescansoEfectivo());
    }
}
