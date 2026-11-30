package com.petfinder.conexion;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Administra la conexion JDBC con la base de datos MySQL de Petfinder.
 *
 * <p>Los parametros se leen del archivo {@code db.properties} ubicado en
 * {@code src/main/resources}. Las variables de entorno {@code PET_DB_USUARIO}
 * y {@code PET_DB_CLAVE} permiten sobrescribir las credenciales sin modificar
 * el codigo fuente.</p>
 *
 * @author Yenny Salas
 */
public final class ConexionBD {

    private static final String ARCHIVO_CONFIGURACION = "db.properties";
    private static final String URL_POR_DEFECTO
            = "jdbc:mysql://localhost:3306/petfinder_db"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";

    private static final Properties CONFIGURACION = cargarConfiguracion();

    private static ConexionBD instancia;

    private ConexionBD() {
        // Clase utilitaria: no se instancia directamente.
    }

    /**
     * Devuelve la instancia unica de la clase (patron Singleton).
     *
     * @return instancia de {@code ConexionBD}
     */
    public static synchronized ConexionBD obtenerInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    /**
     * Abre una conexion nueva con la base de datos.
     *
     * @return conexion JDBC lista para usarse
     * @throws SQLException si no es posible conectar
     */
    public Connection obtenerConexion() throws SQLException {
        cargarDriver();
        String url = CONFIGURACION.getProperty("db.url", URL_POR_DEFECTO);
        String usuario = valorConPrioridadEntorno("PET_DB_USUARIO", "db.usuario", "root");
        String clave = valorConPrioridadEntorno("PET_DB_CLAVE", "db.clave", "");
        return DriverManager.getConnection(url, usuario, clave);
    }

    /**
     * Comprueba si la base de datos responde.
     *
     * @return {@code true} cuando la conexion se establece correctamente
     */
    public boolean probarConexion() {
        try (Connection conexion = obtenerConexion()) {
            return conexion != null && !conexion.isClosed();
        } catch (SQLException excepcion) {
            return false;
        }
    }

    /**
     * Cierra silenciosamente un recurso JDBC.
     *
     * @param recurso recurso a cerrar (puede ser {@code null})
     */
    public static void cerrar(AutoCloseable recurso) {
        if (recurso == null) {
            return;
        }
        try {
            recurso.close();
        } catch (Exception excepcion) {
            // El cierre de un recurso no debe interrumpir el flujo de la aplicacion.
        }
    }

    private void cargarDriver() throws SQLException {
        String driver = CONFIGURACION.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException excepcion) {
            throw new SQLException("No se encontro el driver JDBC: " + driver, excepcion);
        }
    }

    private static String valorConPrioridadEntorno(String variableEntorno,
            String propiedad, String valorPorDefecto) {
        String valorEntorno = System.getenv(variableEntorno);
        if (valorEntorno != null && !valorEntorno.isBlank()) {
            return valorEntorno;
        }
        return CONFIGURACION.getProperty(propiedad, valorPorDefecto);
    }

    private static Properties cargarConfiguracion() {
        Properties propiedades = new Properties();
        try (InputStream entrada = ConexionBD.class.getClassLoader()
                .getResourceAsStream(ARCHIVO_CONFIGURACION)) {
            if (entrada != null) {
                propiedades.load(entrada);
            }
        } catch (IOException excepcion) {
            System.err.println("No fue posible leer " + ARCHIVO_CONFIGURACION
                    + ": " + excepcion.getMessage());
        }
        return propiedades;
    }
}
