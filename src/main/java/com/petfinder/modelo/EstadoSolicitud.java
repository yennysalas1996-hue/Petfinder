package com.petfinder.modelo;

/**
 * Estados posibles de una solicitud de adopcion.
 *
 * @author Yenny Salas
 */
public enum EstadoSolicitud {

    PENDIENTE("Pendiente"),
    APROBADA("Aprobada"),
    RECHAZADA("Rechazada");

    private final String descripcion;

    EstadoSolicitud(String descripcion) {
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
