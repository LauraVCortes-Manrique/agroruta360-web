package co.agroruta.agroruta360.config;

import co.agroruta.agroruta360.exception.AccesoDatosException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Entrega conexiones JDBC a la base de datos de AgroRuta360.
 *
 * <p>Lee la URL, el usuario y la clave de {@code db.properties}. Si existe
 * {@code db-local.properties}, sus valores reemplazan a los anteriores, y las
 * propiedades del sistema ({@code -Ddb.url=...}) tienen la máxima prioridad.
 * Así las credenciales reales nunca se escriben en el código.</p>
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public class ConexionBD {

    private static final String ARCHIVO_CONFIGURACION = "db.properties";
    private static final String ARCHIVO_CONFIGURACION_LOCAL = "db-local.properties";

    private final String url;
    private final String usuario;
    private final String clave;

    /**
     * Crea la fuente de conexiones con datos explícitos.
     *
     * @param url     URL JDBC, por ejemplo {@code jdbc:mysql://localhost:3306/agroruta360}
     * @param usuario usuario de la base de datos
     * @param clave   clave del usuario
     */
    public ConexionBD(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave == null ? "" : clave;
    }

    /**
     * Crea la fuente de conexiones a partir de los archivos de configuración.
     *
     * @return fuente de conexiones configurada
     */
    public static ConexionBD desdeConfiguracion() {
        Properties propiedades = new Properties();
        cargarArchivo(propiedades, ARCHIVO_CONFIGURACION);
        cargarArchivo(propiedades, ARCHIVO_CONFIGURACION_LOCAL);
        registrarControlador(System.getProperty("db.controlador", propiedades.getProperty("db.controlador")));
        return new ConexionBD(
                System.getProperty("db.url", propiedades.getProperty("db.url")),
                System.getProperty("db.usuario", propiedades.getProperty("db.usuario")),
                System.getProperty("db.clave", propiedades.getProperty("db.clave")));
    }

    /**
     * Abre una conexión nueva. Quien la recibe debe cerrarla, idealmente con
     * {@code try-with-resources}.
     *
     * @return conexión abierta
     * @throws AccesoDatosException si no es posible conectarse
     */
    public Connection obtenerConexion() {
        try {
            return DriverManager.getConnection(url, usuario, clave);
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No fue posible conectarse a la base de datos " + url, excepcion);
        }
    }

    /**
     * Devuelve la URL de conexión configurada.
     *
     * @return URL JDBC
     */
    public String getUrl() {
        return url;
    }

    /**
     * Carga la clase del controlador JDBC. En un servidor como Tomcat, los controladores que vienen
     * dentro de la aplicación (WEB-INF/lib) deben registrarse así para que DriverManager los encuentre.
     */
    private static void registrarControlador(String claseControlador) {
        if (claseControlador == null || claseControlador.isBlank()) {
            return;
        }
        try {
            Class.forName(claseControlador.trim());
        } catch (ClassNotFoundException excepcion) {
            throw new AccesoDatosException("No se encontró el controlador JDBC " + claseControlador, excepcion);
        }
    }

    private static void cargarArchivo(Properties propiedades, String nombreArchivo) {
        try (InputStream entrada = ConexionBD.class.getClassLoader().getResourceAsStream(nombreArchivo)) {
            if (entrada != null) {
                propiedades.load(entrada);
            }
        } catch (IOException excepcion) {
            throw new AccesoDatosException("No se pudo leer " + nombreArchivo, excepcion);
        }
    }
}
