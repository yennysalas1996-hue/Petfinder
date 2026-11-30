package com.petfinder.modelo;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Persona interesada en adoptar una mascota.
 *
 * @author Yenny Salas
 */
public class Adoptante {

    private Integer idAdoptante;
    private String documento;
    private String nombres;
    private String apellidos;
    private String telefono;
    private String correo;
    private String direccion;
    private LocalDate fechaRegistro;

    public Adoptante() {
        this.fechaRegistro = LocalDate.now();
    }

    public Adoptante(Integer idAdoptante, String documento, String nombres, String apellidos,
            String telefono, String correo, String direccion, LocalDate fechaRegistro) {
        this.idAdoptante = idAdoptante;
        this.documento = documento;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
        this.fechaRegistro = fechaRegistro;
    }

    public Integer getIdAdoptante() {
        return idAdoptante;
    }

    public void setIdAdoptante(Integer idAdoptante) {
        this.idAdoptante = idAdoptante;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    @Override
    public String toString() {
        return getNombreCompleto() + " - " + documento;
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof Adoptante)) {
            return false;
        }
        Adoptante otro = (Adoptante) objeto;
        return idAdoptante != null && Objects.equals(idAdoptante, otro.idAdoptante);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idAdoptante);
    }
}
