package com.petfinder.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias basicas del modelo Mascota.
 *
 * @author Yenny Salas
 */
class MascotaTest {

    @Test
    void debeIniciarConEstadoDisponibleYFechaActual() {
        Mascota mascota = new Mascota();

        assertEquals(EstadoMascota.DISPONIBLE, mascota.getEstado());
        assertEquals(LocalDate.now(), mascota.getFechaIngreso());
        assertNull(mascota.getIdMascota());
    }

    @Test
    void debeConservarLosDatosAsignados() {
        Mascota mascota = new Mascota();
        mascota.setIdMascota(7);
        mascota.setNombre("Rocky");
        mascota.setEspecie(Especie.PERRO);
        mascota.setSexo(Sexo.MACHO);
        mascota.setEdadMeses(18);

        assertEquals(7, mascota.getIdMascota());
        assertEquals("Rocky", mascota.getNombre());
        assertEquals(Especie.PERRO, mascota.getEspecie());
        assertEquals(Sexo.MACHO, mascota.getSexo());
        assertEquals(18, mascota.getEdadMeses());
        assertEquals("Rocky (Perro)", mascota.toString());
    }

    @Test
    void dosMascotasConElMismoIdDebenSerIguales() {
        Mascota primera = new Mascota();
        primera.setIdMascota(3);
        Mascota segunda = new Mascota();
        segunda.setIdMascota(3);

        assertEquals(primera, segunda);
        assertEquals(primera.hashCode(), segunda.hashCode());
    }
}
