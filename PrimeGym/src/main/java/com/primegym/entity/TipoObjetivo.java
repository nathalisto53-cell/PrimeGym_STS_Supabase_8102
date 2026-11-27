package com.primegym.entity;

public enum TipoObjetivo {
    BAJAR_PESO("Bajar de peso"),
    SUBIR_PESO("Subir de peso"),
    AUMENTAR_MASA_MUSCULAR("Aumentar masa muscular"),
    AUMENTAR_MEDIDAS("Aumentar medidas musculares"),
    REDUCIR_MEDIDAS("Reducir medidas corporales"),
    MEJORAR_FUERZA("Mejorar fuerza"),
    MEJORAR_RESISTENCIA("Mejorar resistencia"),
    MANTENER_CONDICION("Mantener la condición física"),
    OTRO("Otro objetivo personalizado");

    private final String etiqueta;

    TipoObjetivo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
