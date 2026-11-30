package com.petfinder.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.petfinder.conexion.ConexionBD;
import com.petfinder.modelo.EstadoMascota;
import com.petfinder.modelo.Especie;
import com.petfinder.modelo.Mascota;
import com.petfinder.modelo.Sexo;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Prueba de integracion del CRUD de mascotas contra MySQL.
 *
 * <p>La prueba se omite automaticamente si la base de datos no esta disponible,
 * de modo que {@code mvn test} funciona incluso sin servidor MySQL activo.</p>
 *
 * @author Yenny Salas
 */
class MascotaDAOTest {

    private MascotaDAO mascotaDao;

    @BeforeEach
    void verificarBaseDeDatos() {
        Assumptions.assumeTrue(
                ConexionBD.obtenerInstancia().probarConexion(),
                "La base de datos petfinder_db no esta disponible; se omite la prueba.");
        mascotaDao = new MascotaDAO();
    }

    @Test
    void debeEjecutarInsertarConsultarActualizarYEliminar() throws SQLException {
        Mascota mascota = new Mascota();
        mascota.setNombre("Mascota de prueba");
        mascota.setEspecie(Especie.PERRO);
        mascota.setRaza("Criolla");
        mascota.setEdadMeses(12);
        mascota.setSexo(Sexo.HEMBRA);
        mascota.setEstado(EstadoMascota.DISPONIBLE);
        mascota.setDescripcion("Registro generado por la prueba automatizada");
        mascota.setFechaIngreso(LocalDate.now());

        int idGenerado = mascotaDao.insertar(mascota);
        assertTrue(idGenerado > 0, "El identificador generado debe ser mayor que cero");

        try {
            Optional<Mascota> encontrada = mascotaDao.buscarPorId(idGenerado);
            assertTrue(encontrada.isPresent(), "La mascota debe existir despues de insertarla");
            assertEquals("Mascota de prueba", encontrada.get().getNombre());

            encontrada.get().setNombre("Mascota actualizada");
            encontrada.get().setEstado(EstadoMascota.ADOPTADO);
            assertTrue(mascotaDao.actualizar(encontrada.get()));

            Optional<Mascota> actualizada = mascotaDao.buscarPorId(idGenerado);
            assertTrue(actualizada.isPresent());
            assertEquals("Mascota actualizada", actualizada.get().getNombre());
            assertEquals(EstadoMascota.ADOPTADO, actualizada.get().getEstado());

            assertTrue(mascotaDao.listar().stream()
                    .anyMatch(registro -> registro.getIdMascota() == idGenerado));
        } finally {
            assertTrue(mascotaDao.eliminar(idGenerado));
        }

        assertFalse(mascotaDao.buscarPorId(idGenerado).isPresent());
    }
}
