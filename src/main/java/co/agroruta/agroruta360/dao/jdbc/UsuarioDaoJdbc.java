package co.agroruta.agroruta360.dao.jdbc;

import co.agroruta.agroruta360.config.ConexionBD;
import co.agroruta.agroruta360.dao.UsuarioDao;
import co.agroruta.agroruta360.exception.AccesoDatosException;
import co.agroruta.agroruta360.model.RolUsuario;
import co.agroruta.agroruta360.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC de {@link UsuarioDao}.
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public class UsuarioDaoJdbc implements UsuarioDao {

    private static final String SQL_BASE = "SELECT id_usuario, nombre_completo, correo, rol, municipio FROM usuarios";

    private final ConexionBD conexionBD;

    /**
     * Crea el DAO con la fuente de conexiones que debe usar.
     *
     * @param conexionBD fuente de conexiones
     */
    public UsuarioDaoJdbc(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    @Override
    public List<Usuario> listarPorRol(RolUsuario rol) {
        return consultar(SQL_BASE + " WHERE rol = ? ORDER BY nombre_completo", rol.name());
    }

    @Override
    public Optional<Usuario> buscarPorId(long idUsuario) {
        return consultar(SQL_BASE + " WHERE id_usuario = ?", idUsuario).stream().findFirst();
    }

    private List<Usuario> consultar(String sql, Object parametro) {
        try (Connection conexion = conexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setObject(1, parametro);
            List<Usuario> usuarios = new ArrayList<>();
            try (ResultSet filas = sentencia.executeQuery()) {
                while (filas.next()) {
                    usuarios.add(new Usuario(filas.getLong("id_usuario"), filas.getString("nombre_completo"),
                            filas.getString("correo"), RolUsuario.valueOf(filas.getString("rol")),
                            filas.getString("municipio")));
                }
            }
            return usuarios;
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudo consultar los usuarios", excepcion);
        }
    }
}
