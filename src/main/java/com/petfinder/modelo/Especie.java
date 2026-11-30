package com.petfinder.modelo;

/**
 * Especies de mascotas que administra el sistema Petfinder.
 *
 * @author Yenny Salas
 */
public enum Especie {

    PERRO("Perro"),
    GATO("Gato"),
    AVE("Ave"),
    OTRO("Otro");

    private final String descripcion;

    Especie(String descripcion) {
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
