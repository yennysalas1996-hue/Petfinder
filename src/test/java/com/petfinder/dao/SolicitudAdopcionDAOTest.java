package com.petfinder.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.petfinder.conexion.ConexionBD;
import com.petfinder.modelo.Adoptante;
import com.petfinder.modelo.EstadoMascota;
import com.petfinder.modelo.EstadoSolicitud;
import com.petfinder.modelo.Especie;
import com.petfinder.modelo.Mascota;
import com.petfinder.modelo.Sexo;
import com.petfinder.modelo.SolicitudAdopcion;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Prueba de integracion del CRUD de solicitudes de adopcion contra MySQL.
 *
 * @author Yenny Salas
 */
class SolicitudAdopcionDAOTest {

    private SolicitudAdopcionDAO solicitudDao;
    private MascotaDAO mascotaDao;
    private AdoptanteDAO adoptanteDao;

    @BeforeEach
    void verificarBaseDeDatos() {
        Assumptions.assumeTrue(
                ConexionBD.obtenerInstancia().probarConexion(),
                "La base de datos petfinder_db no esta disponible; se omite la prueba.");
        solicitudDao = new SolicitudAdopcionDAO();
        mascotaDao = new MascotaDAO();
        adoptanteDao = new AdoptanteDAO();
    }

    @Test
    void debeEjecutarInsertarConsultarActualizarYEliminar() throws SQLException {
        Mascota mascota = new Mascota();
        mascota.setNombre("Mascota solicitud");
        mascota.setEspecie(Especie.GATO);
        mascota.setSexo(Sexo.HEMBRA);
        mascota.setEstado(EstadoMascota.DISPONIBLE);
        mascota.setFechaIngreso(LocalDate.now());
        int idMascota = mascotaDao.insertar(mascota);

        Adoptante adoptante = new Adoptante();
        adoptante.setDocumento("S" + System.currentTimeMillis());
        adoptante.setNombres("Solicitante");
        adoptante.setApellidos("De Prueba");
        adoptante.setFechaRegistro(LocalDate.now());
        int idAdoptante = adoptanteDao.insertar(adoptante);

        try {
            SolicitudAdopcion solicitud = new SolicitudAdopcion();
            solicitud.setIdMascota(idMascota);
            solicitud.setIdAdoptante(idAdoptante);
            solicitud.setFechaSolicitud(LocalDate.now());
            solicitud.setEstado(EstadoSolicitud.PENDIENTE);
            solicitud.setObservaciones("Solicitud generada por la prueba automatizada");

            int idSolicitud = solicitudDao.insertar(solicitud);
            assertTrue(idSolicitud > 0);

            try {
                Optional<SolicitudAdopcion> encontrada = solicitudDao.buscarPorId(idSolicitud);
                assertTrue(encontrada.isPresent());
                assertEquals(EstadoSolicitud.PENDIENTE, encontrada.get().getEstado());
                assertEquals("Mascota solicitud", encontrada.get().getNombreMascota());

                encontrada.get().setEstado(EstadoSolicitud.APROBADA);
                assertTrue(solicitudDao.actualizar(encontrada.get()));

                Optional<SolicitudAdopcion> actualizada = solicitudDao.buscarPorId(idSolicitud);
                assertTrue(actualizada.isPresent());
                assertEquals(EstadoSolicitud.APROBADA, actualizada.get().getEstado());

                assertTrue(solicitudDao.listar().stream()
                        .anyMatch(registro -> registro.getIdSolicitud() == idSolicitud));
            } finally {
                assertTrue(solicitudDao.eliminar(idSolicitud));
            }

            assertFalse(solicitudDao.buscarPorId(idSolicitud).isPresent());
        } finally {
            mascotaDao.eliminar(idMascota);
            adoptanteDao.eliminar(idAdoptante);
        }
    }
}
