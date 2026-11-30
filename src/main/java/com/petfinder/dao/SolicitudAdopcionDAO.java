package com.petfinder.dao;

import com.petfinder.conexion.ConexionBD;
import com.petfinder.modelo.EstadoSolicitud;
import com.petfinder.modelo.SolicitudAdopcion;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Operaciones CRUD sobre la tabla {@code solicitud_adopcion}.
 *
 * @author Yenny Salas
 */
public class SolicitudAdopcionDAO {

    private static final String INSERTAR
            = "INSERT INTO solicitud_adopcion (id_mascota, id_adoptante, fecha_solicitud, estado, observaciones) "
            + "VALUES (?, ?, ?, ?, ?)";

    private static final String ACTUALIZAR
            = "UPDATE solicitud_adopcion SET id_mascota = ?, id_adoptante = ?, fecha_solicitud = ?, "
            + "estado = ?, observaciones = ? WHERE id_solicitud = ?";

    private static final String ELIMINAR
            = "DELETE FROM solicitud_adopcion WHERE id_solicitud = ?";

    private static final String LISTAR
            = "SELECT s.id_solicitud, s.id_mascota, s.id_adoptante, s.fecha_solicitud, s.estado, "
            + "s.observaciones, m.nombre AS nombre_mascota, "
            + "CONCAT(a.nombres, ' ', a.apellidos) AS nombre_adoptante "
            + "FROM solicitud_adopcion s "
            + "INNER JOIN mascota m ON m.id_mascota = s.id_mascota "
            + "INNER JOIN adoptante a ON a.id_adoptante = s.id_adoptante "
            + "ORDER BY s.id_solicitud";

    private static final String BUSCAR_POR_ID
            = "SELECT s.id_solicitud, s.id_mascota, s.id_adoptante, s.fecha_solicitud, s.estado, "
            + "s.observaciones, m.nombre AS nombre_mascota, "
            + "CONCAT(a.nombres, ' ', a.apellidos) AS nombre_adoptante "
            + "FROM solicitud_adopcion s "
            + "INNER JOIN mascota m ON m.id_mascota = s.id_mascota "
            + "INNER JOIN adoptante a ON a.id_adoptante = s.id_adoptante "
            + "WHERE s.id_solicitud = ?";

    /**
     * Inserta una solicitud de adopcion y devuelve el identificador generado.
     *
     * @param solicitud datos a registrar
     * @return identificador asignado por la base de datos
     * @throws SQLException si ocurre un error de acceso a datos
     */
    public int insertar(SolicitudAdopcion solicitud) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerInstancia().obtenerConexion();
                PreparedStatement sentencia
                = conexion.prepareStatement(INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setInt(1, solicitud.getIdMascota());
            sentencia.setInt(2, solicitud.getIdAdoptante());
            sentencia.setDate(3, Date.valueOf(solicitud.getFechaSolicitud()));
            sentencia.setString(4, solicitud.getEstado().name());
            sentencia.setString(5, solicitud.getObservaciones());

            sentencia.executeUpdate();

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    int idGenerado = claves.getInt(1);
                    solicitud.setIdSolicitud(idGenerado);
                    return idGenerado;
                }
            }
            return 0;
        }
    }

    /**
     * Actualiza una solicitud de adopcion existente.
     *
     * @param solicitud solicitud con el identificador a modificar
     * @return {@code true} si se actualizo al menos un registro
     * @throws SQLException si ocurre un error de acceso a datos
     */
    public boolean actualizar(SolicitudAdopcion solicitud) throws SQLException {
        if (solicitud.getIdSolicitud() == null) {
            throw new IllegalArgumentException("La solicitud debe tener un identificador para actualizar.");
        }
        try (Connection conexion = ConexionBD.obtenerInstancia().obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(ACTUALIZAR)) {

            sentencia.setInt(1, solicitud.getIdMascota());
            sentencia.setInt(2, solicitud.getIdAdoptante());
            sentencia.setDate(3, Date.valueOf(solicitud.getFechaSolicitud()));
            sentencia.setString(4, solicitud.getEstado().name());
            sentencia.setString(5, solicitud.getObservaciones());
            sentencia.setInt(6, solicitud.getIdSolicitud());

            return sentencia.executeUpdate() > 0;
        }
    }

    /**
     * Elimina una solicitud de adopcion por su identificador.
     *
     * @param idSolicitud identificador de la solicitud
     * @return {@code true} si se elimino el registro
     * @throws SQLException si ocurre un error de acceso a datos
     */
    public boolean eliminar(int idSolicitud) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerInstancia().obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(ELIMINAR)) {

            sentencia.setInt(1, idSolicitud);
            return sentencia.executeUpdate() > 0;
        }
    }

    /**
     * Consulta todas las solicitudes junto con los nombres de mascota y adoptante.
     *
     * @return lista de solicitudes ordenada por identificador
     * @throws SQLException si ocurre un error de acceso a datos
     */
    public List<SolicitudAdopcion> listar() throws SQLException {
        List<SolicitudAdopcion> solicitudes = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerInstancia().obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(LISTAR);
                ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                solicitudes.add(mapear(resultado));
            }
        }
        return solicitudes;
    }

    /**
     * Busca una solicitud de adopcion por su identificador.
     *
     * @param idSolicitud identificador a consultar
     * @return {@code Optional} con la solicitud encontrada
     * @throws SQLException si ocurre un error de acceso a datos
     */
    public Optional<SolicitudAdopcion> buscarPorId(int idSolicitud) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerInstancia().obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(BUSCAR_POR_ID)) {

            sentencia.setInt(1, idSolicitud);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapear(resultado));
                }
            }
        }
        return Optional.empty();
    }

    private SolicitudAdopcion mapear(ResultSet resultado) throws SQLException {
        SolicitudAdopcion solicitud = new SolicitudAdopcion();
        solicitud.setIdSolicitud(resultado.getInt("id_solicitud"));
        solicitud.setIdMascota(resultado.getInt("id_mascota"));
        solicitud.setIdAdoptante(resultado.getInt("id_adoptante"));
        Date fecha = resultado.getDate("fecha_solicitud");
        solicitud.setFechaSolicitud(fecha == null ? null : fecha.toLocalDate());
        solicitud.setEstado(EstadoSolicitud.valueOf(resultado.getString("estado")));
        solicitud.setObservaciones(resultado.getString("observaciones"));
        solicitud.setNombreMascota(resultado.getString("nombre_mascota"));
        solicitud.setNombreAdoptante(resultado.getString("nombre_adoptante"));
        return solicitud;
    }
}
