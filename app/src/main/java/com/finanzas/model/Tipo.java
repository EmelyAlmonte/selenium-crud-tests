package com.finanzas.model;

public enum Tipo {
    INGRESO("Ingreso"),
    GASTO("Gasto");

    private final String etiqueta;

    Tipo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}