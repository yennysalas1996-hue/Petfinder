package com.petfinder.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.petfinder.conexion.ConexionBD;
import com.petfinder.modelo.Adoptante;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Prueba de integracion del CRUD de adoptantes contra MySQL.
 *
 * @author Yenny Salas
 */
class AdoptanteDAOTest {

    private AdoptanteDAO adoptanteDao;

    @BeforeEach
    void verificarBaseDeDatos() {
        Assumptions.assumeTrue(
                ConexionBD.obtenerInstancia().probarConexion(),
                "La base de datos petfinder_db no esta disponible; se omite la prueba.");
        adoptanteDao = new AdoptanteDAO();
    }

    @Test
    void debeEjecutarInsertarConsultarActualizarYEliminar() throws SQLException {
        String documento = "T" + System.currentTimeMillis();

        Adoptante adoptante = new Adoptante();
        adoptante.setDocumento(documento);
        adoptante.setNombres("Adoptante");
        adoptante.setApellidos("De Prueba");
        adoptante.setTelefono("3000000000");
        adoptante.setCorreo("prueba@correo.com");
        adoptante.setDireccion("Calle de prueba");
        adoptante.setFechaRegistro(LocalDate.now());

        int idGenerado = adoptanteDao.insertar(adoptante);
        assertTrue(idGenerado > 0, "El identificador generado debe ser mayor que cero");

        try {
            Optional<Adoptante> encontrado = adoptanteDao.buscarPorId(idGenerado);
            assertTrue(encontrado.isPresent(), "El adoptante debe existir despues de insertarlo");
            assertEquals(documento, encontrado.get().getDocumento());

            encontrado.get().setTelefono("3111111111");
            assertTrue(adoptanteDao.actualizar(encontrado.get()));

            Optional<Adoptante> actualizado = adoptanteDao.buscarPorId(idGenerado);
            assertTrue(actualizado.isPresent());
            assertEquals("3111111111", actualizado.get().getTelefono());

            assertTrue(adoptanteDao.listar().stream()
                    .anyMatch(registro -> registro.getIdAdoptante() == idGenerado));
        } finally {
            assertTrue(adoptanteDao.eliminar(idGenerado));
        }

        assertFalse(adoptanteDao.buscarPorId(idGenerado).isPresent());
    }
}
