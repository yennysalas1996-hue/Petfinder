package com.petfinder.modelo;

/**
 * Estados posibles de una mascota dentro del proceso de adopcion.
 *
 * @author Yenny Salas
 */
public enum EstadoMascota {

    DISPONIBLE("Disponible"),
    EN_PROCESO("En proceso"),
    ADOPTADO("Adoptado");

    private final String descripcion;

    EstadoMascota(String descripcion) {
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
