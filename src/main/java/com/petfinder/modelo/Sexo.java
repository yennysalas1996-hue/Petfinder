package com.petfinder.modelo;

/**
 * Sexo de la mascota.
 *
 * @author Yenny Salas
 */
public enum Sexo {

    MACHO("Macho"),
    HEMBRA("Hembra");

    private final String descripcion;

    Sexo(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
