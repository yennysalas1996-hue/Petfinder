package com.petfinder.modelo;

import java.time.LocalDate;

/**
 * Solicitud de adopcion que relaciona una mascota con un adoptante.
 *
 * @author Yenny Salas
 */
public class SolicitudAdopcion {

    private Integer idSolicitud;
    private Integer idMascota;
    private Integer idAdoptante;
    private LocalDate fechaSolicitud;
    private EstadoSolicitud estado;
    private String observaciones;

    /** Campos de apoyo para mostrar informacion en la interfaz (JOIN). */
    private String nombreMascota;
    private String nombreAdoptante;

    public SolicitudAdopcion() {
        this.fechaSolicitud = LocalDate.now();
        this.estado = EstadoSolicitud.PENDIENTE;
    }

    public SolicitudAdopcion(Integer idSolicitud, Integer idMascota, Integer idAdoptante,
            LocalDate fechaSolicitud, EstadoSolicitud estado, String observaciones) {
        this.idSolicitud = idSolicitud;
        this.idMascota = idMascota;
        this.idAdoptante = idAdoptante;
        this.fechaSolicitud = fechaSolicitud;
        this.estado = estado;
        this.observaciones = observaciones;
    }

    public Integer getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(Integer idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public Integer getIdMascota() {
        return idMascota;
    }

    public void setIdMascota(Integer idMascota) {
        this.idMascota = idMascota;
    }

    public Integer getIdAdoptante() {
        return idAdoptante;
    }

    public void setIdAdoptante(Integer idAdoptante) {
        this.idAdoptante = idAdoptante;
    }

    public LocalDate getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(LocalDate fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public void setEstado(EstadoSolicitud estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getNombreMascota() {
        return nombreMascota;
    }

    public void setNombreMascota(String nombreMascota) {
        this.nombreMascota = nombreMascota;
    }

    public String getNombreAdoptante() {
        return nombreAdoptante;
    }

    public void setNombreAdoptante(String nombreAdoptante) {
        this.nombreAdoptante = nombreAdoptante;
    }

    @Override
    public String toString() {
        return "Solicitud #" + idSolicitud;
    }
}
