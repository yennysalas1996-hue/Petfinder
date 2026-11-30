package com.petfinder.modelo;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Representa una mascota registrada en Petfinder.
 *
 * @author Yenny Salas
 */
public class Mascota {

    private Integer idMascota;
    private String nombre;
    private Especie especie;
    private String raza;
    private Integer edadMeses;
    private Sexo sexo;
    private EstadoMascota estado;
    private String descripcion;
    private LocalDate fechaIngreso;

    public Mascota() {
        this.estado = EstadoMascota.DISPONIBLE;
        this.fechaIngreso = LocalDate.now();
    }

    public Mascota(Integer idMascota, String nombre, Especie especie, String raza,
            Integer edadMeses, Sexo sexo, EstadoMascota estado, String descripcion,
            LocalDate fechaIngreso) {
        this.idMascota = idMascota;
        this.nombre = nombre;
        this.especie = especie;
        this.raza = raza;
        this.edadMeses = edadMeses;
        this.sexo = sexo;
        this.estado = estado;
        this.descripcion = descripcion;
        this.fechaIngreso = fechaIngreso;
    }

    public Integer getIdMascota() {
        return idMascota;
    }

    public void setIdMascota(Integer idMascota) {
        this.idMascota = idMascota;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Especie getEspecie() {
        return especie;
    }

    public void setEspecie(Especie especie) {
        this.especie = especie;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        this.raza = raza;
    }

    public Integer getEdadMeses() {
        return edadMeses;
    }

    public void setEdadMeses(Integer edadMeses) {
        this.edadMeses = edadMeses;
    }

    public Sexo getSexo() {
        return sexo;
    }

    public void setSexo(Sexo sexo) {
        this.sexo = sexo;
    }

    public EstadoMascota getEstado() {
        return estado;
    }

    public void setEstado(EstadoMascota estado) {
        this.estado = estado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    @Override
    public String toString() {
        return nombre + " (" + especie + ")";
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof Mascota)) {
            return false;
        }
        Mascota otra = (Mascota) objeto;
        return idMascota != null && Objects.equals(idMascota, otra.idMascota);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idMascota);
    }
}
