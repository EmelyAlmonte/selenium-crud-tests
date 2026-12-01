package com.finanzas.model;

public enum Categoria {
    SALARIO("Salario", "Ingreso"),
    OTROS_INGRESOS("Otros ingresos", "Ingreso"),
    VIVIENDA("Vivienda", "Necesidad"),
    ALIMENTACION("Alimentaci\u00f3n", "Necesidad"),
    TRANSPORTE("Transporte", "Necesidad"),
    SERVICIOS("Servicios", "Necesidad"),
    ENTRETENIMIENTO("Entretenimiento", "Gusto"),
    COMPRAS("Compras", "Gusto"),
    AHORRO("Ahorro", "Ahorro");

    private final String etiqueta;
    private final String grupo;

    Categoria(String etiqueta, String grupo) {
        this.etiqueta = etiqueta;
        this.grupo = grupo;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getGrupo() {
        return grupo;
    }
}