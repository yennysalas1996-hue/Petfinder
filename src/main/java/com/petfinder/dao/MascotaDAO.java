package com.petfinder.dao;

import com.petfinder.conexion.ConexionBD;
import com.petfinder.modelo.EstadoMascota;
import com.petfinder.modelo.Especie;
import com.petfinder.modelo.Mascota;
import com.petfinder.modelo.Sexo;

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
 * Operaciones CRUD sobre la tabla {@code mascota}.
 *
 * @author Yenny Salas
 */
public class MascotaDAO {

    private static final String INSERTAR
            = "INSERT INTO mascota (nombre, especie, raza, edad_meses, sexo, estado, descripcion, fecha_ingreso) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String ACTUALIZAR
            = "UPDATE mascota SET nombre = ?, especie = ?, raza = ?, edad_meses = ?, sexo = ?, "
            + "estado = ?, descripcion = ?, fecha_ingreso = ? WHERE id_mascota = ?";

    private static final String ELIMINAR
            = "DELETE FROM mascota WHERE id_mascota = ?";

    private static final String LISTAR
            = "SELECT id_mascota, nombre, especie, raza, edad_meses, sexo, estado, descripcion, "
            + "fecha_ingreso FROM mascota ORDER BY id_mascota";

    private static final String BUSCAR_POR_ID
            = "SELECT id_mascota, nombre, especie, raza, edad_meses, sexo, estado, descripcion, "
            + "fecha_ingreso FROM mascota WHERE id_mascota = ?";

    /**
     * Inserta una mascota y devuelve el identificador generado.
     *
     * @param mascota datos a registrar
     * @return identificador asignado por la base de datos
     * @throws SQLException si ocurre un error de acceso a datos
     */
    public int insertar(Mascota mascota) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerInstancia().obtenerConexion();
                PreparedStatement sentencia
                = conexion.prepareStatement(INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            sentencia.setString(1, mascota.getNombre());
            sentencia.setString(2, mascota.getEspecie().name());
            sentencia.setString(3, mascota.getRaza());
            asignarEnteroOpcional(sentencia, 4, mascota.getEdadMeses());
            sentencia.setString(5, mascota.getSexo().name());
            sentencia.setString(6, mascota.getEstado().name());
            sentencia.setString(7, mascota.getDescripcion());
            sentencia.setDate(8, Date.valueOf(mascota.getFechaIngreso()));

            sentencia.executeUpdate();

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    int idGenerado = claves.getInt(1);
                    mascota.setIdMascota(idGenerado);
                    return idGenerado;
                }
            }
            return 0;
        }
    }

    /**
     * Actualiza los datos de una mascota existente.
     *
     * @param mascota mascota con el identificador a modificar
     * @return {@code true} si se actualizo al menos un registro
     * @throws SQLException si ocurre un error de acceso a datos
     */
    public boolean actualizar(Mascota mascota) throws SQLException {
        if (mascota.getIdMascota() == null) {
            throw new IllegalArgumentException("La mascota debe tener un identificador para actualizar.");
        }
        try (Connection conexion = ConexionBD.obtenerInstancia().obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(ACTUALIZAR)) {

            sentencia.setString(1, mascota.getNombre());
            sentencia.setString(2, mascota.getEspecie().name());
            sentencia.setString(3, mascota.getRaza());
            asignarEnteroOpcional(sentencia, 4, mascota.getEdadMeses());
            sentencia.setString(5, mascota.getSexo().name());
            sentencia.setString(6, mascota.getEstado().name());
            sentencia.setString(7, mascota.getDescripcion());
            sentencia.setDate(8, Date.valueOf(mascota.getFechaIngreso()));
            sentencia.setInt(9, mascota.getIdMascota());

            return sentencia.executeUpdate() > 0;
        }
    }

    /**
     * Elimina una mascota por su identificador.
     *
     * @param idMascota identificador de la mascota
     * @return {@code true} si se elimino el registro
     * @throws SQLException si ocurre un error de acceso a datos
     */
    public boolean eliminar(int idMascota) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerInstancia().obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(ELIMINAR)) {

            sentencia.setInt(1, idMascota);
            return sentencia.executeUpdate() > 0;
        }
    }

    /**
     * Consulta todas las mascotas registradas.
     *
     * @return lista de mascotas ordenada por identificador
     * @throws SQLException si ocurre un error de acceso a datos
     */
    public List<Mascota> listar() throws SQLException {
        List<Mascota> mascotas = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerInstancia().obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(LISTAR);
                ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                mascotas.add(mapear(resultado));
            }
        }
        return mascotas;
    }

    /**
     * Busca una mascota por su identificador.
     *
     * @param idMascota identificador a consultar
     * @return {@code Optional} con la mascota encontrada
     * @throws SQLException si ocurre un error de acceso a datos
     */
    public Optional<Mascota> buscarPorId(int idMascota) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerInstancia().obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(BUSCAR_POR_ID)) {

            sentencia.setInt(1, idMascota);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapear(resultado));
                }
            }
        }
        return Optional.empty();
    }

    private Mascota mapear(ResultSet resultado) throws SQLException {
        Mascota mascota = new Mascota();
        mascota.setIdMascota(resultado.getInt("id_mascota"));
        mascota.setNombre(resultado.getString("nombre"));
        mascota.setEspecie(Especie.valueOf(resultado.getString("especie")));
        mascota.setRaza(resultado.getString("raza"));
        int edad = resultado.getInt("edad_meses");
        mascota.setEdadMeses(resultado.wasNull() ? null : edad);
        mascota.setSexo(Sexo.valueOf(resultado.getString("sexo")));
        mascota.setEstado(EstadoMascota.valueOf(resultado.getString("estado")));
        mascota.setDescripcion(resultado.getString("descripcion"));
        Date fecha = resultado.getDate("fecha_ingreso");
        mascota.setFechaIngreso(fecha == null ? null : fecha.toLocalDate());
        return mascota;
    }

    private void asignarEnteroOpcional(PreparedStatement sentencia, int indice, Integer valor)
            throws SQLException {
        if (valor == null) {
            sentencia.setNull(indice, java.sql.Types.INTEGER);
        } else {
            sentencia.setInt(indice, valor);
        }
    }
}
