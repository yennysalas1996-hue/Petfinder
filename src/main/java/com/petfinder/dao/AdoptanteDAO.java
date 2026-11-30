package com.petfinder.dao;

import com.petfinder.conexion.ConexionBD;
import com.petfinder.modelo.Adoptante;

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
 * Operaciones CRUD sobre la tabla {@code adoptante}.
 *
 * @author Yenny Salas
 */
public class AdoptanteDAO {

    private static final String INSERTAR
            = "INSERT INTO adoptante (documento, nombres, apellidos, telefono, correo, direccion, fecha_registro) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String ACTUALIZAR
            = "UPDATE adoptante SET documento = ?, nombres = ?, apellidos = ?, telefono = ?, "
            + "correo = ?, direccion = ?, fecha_registro = ? WHERE id_adoptante = ?";

    private static final String ELIMINAR
            = "DELETE FROM adoptante WHERE id_adoptante = ?";

    private static final String LISTAR
            = "SELECT id_adoptante, documento, nombres, apellidos, telefono, correo, direccion, "
            + "fecha_registro FROM adoptante ORDER BY id_adoptante";

    private static final String BUSCAR_POR_ID
            = "SELECT id_adoptante, documento, nombres, apellidos, telefono, correo, direccion, "
            + "fecha_registro FROM adoptante WHERE id_adoptante = ?";

    /**
     * Inserta un adoptante y devuelve el identificador generado.
     *
     * @param adoptante datos a registrar
     * @return identificador asignado por la base de datos
     * @throws SQLException si ocurre un error de acceso a datos
     */
    public int insertar(Adoptante adoptante) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerInstancia().obtenerConexion();
                PreparedStatement sentencia
                = conexion.prepareStatement(INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setString(1, adoptante.getDocumento());
            sentencia.setString(2, adoptante.getNombres());
            sentencia.setString(3, adoptante.getApellidos());
            sentencia.setString(4, adoptante.getTelefono());
            sentencia.setString(5, adoptante.getCorreo());
            sentencia.setString(6, adoptante.getDireccion());
            sentencia.setDate(7, Date.valueOf(adoptante.getFechaRegistro()));

            sentencia.executeUpdate();

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    int idGenerado = claves.getInt(1);
                    adoptante.setIdAdoptante(idGenerado);
                    return idGenerado;
                }
            }
            return 0;
        }
    }

    /**
     * Actualiza los datos de un adoptante existente.
     *
     * @param adoptante adoptante con el identificador a modificar
     * @return {@code true} si se actualizo al menos un registro
     * @throws SQLException si ocurre un error de acceso a datos
     */
    public boolean actualizar(Adoptante adoptante) throws SQLException {
        if (adoptante.getIdAdoptante() == null) {
            throw new IllegalArgumentException("El adoptante debe tener un identificador para actualizar.");
        }
        try (Connection conexion = ConexionBD.obtenerInstancia().obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(ACTUALIZAR)) {

            sentencia.setString(1, adoptante.getDocumento());
            sentencia.setString(2, adoptante.getNombres());
            sentencia.setString(3, adoptante.getApellidos());
            sentencia.setString(4, adoptante.getTelefono());
            sentencia.setString(5, adoptante.getCorreo());
            sentencia.setString(6, adoptante.getDireccion());
            sentencia.setDate(7, Date.valueOf(adoptante.getFechaRegistro()));
            sentencia.setInt(8, adoptante.getIdAdoptante());

            return sentencia.executeUpdate() > 0;
        }
    }

    /**
     * Elimina un adoptante por su identificador.
     *
     * @param idAdoptante identificador del adoptante
     * @return {@code true} si se elimino el registro
     * @throws SQLException si ocurre un error de acceso a datos
     */
    public boolean eliminar(int idAdoptante) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerInstancia().obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(ELIMINAR)) {

            sentencia.setInt(1, idAdoptante);
            return sentencia.executeUpdate() > 0;
        }
    }

    /**
     * Consulta todos los adoptantes registrados.
     *
     * @return lista de adoptantes ordenada por identificador
     * @throws SQLException si ocurre un error de acceso a datos
     */
    public List<Adoptante> listar() throws SQLException {
        List<Adoptante> adoptantes = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerInstancia().obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(LISTAR);
                ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                adoptantes.add(mapear(resultado));
            }
        }
        return adoptantes;
    }

    /**
     * Busca un adoptante por su identificador.
     *
     * @param idAdoptante identificador a consultar
     * @return {@code Optional} con el adoptante encontrado
     * @throws SQLException si ocurre un error de acceso a datos
     */
    public Optional<Adoptante> buscarPorId(int idAdoptante) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerInstancia().obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(BUSCAR_POR_ID)) {

            sentencia.setInt(1, idAdoptante);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapear(resultado));
                }
            }
        }
        return Optional.empty();
    }

    private Adoptante mapear(ResultSet resultado) throws SQLException {
        Adoptante adoptante = new Adoptante();
        adoptante.setIdAdoptante(resultado.getInt("id_adoptante"));
        adoptante.setDocumento(resultado.getString("documento"));
        adoptante.setNombres(resultado.getString("nombres"));
        adoptante.setApellidos(resultado.getString("apellidos"));
        adoptante.setTelefono(resultado.getString("telefono"));
        adoptante.setCorreo(resultado.getString("correo"));
        adoptante.setDireccion(resultado.getString("direccion"));
        Date fecha = resultado.getDate("fecha_registro");
        adoptante.setFechaRegistro(fecha == null ? null : fecha.toLocalDate());
        return adoptante;
    }
}
