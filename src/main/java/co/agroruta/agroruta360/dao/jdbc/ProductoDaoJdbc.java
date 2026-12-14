package co.agroruta.agroruta360.dao.jdbc;

import co.agroruta.agroruta360.config.ConexionBD;
import co.agroruta.agroruta360.dao.ProductoDao;
import co.agroruta.agroruta360.exception.AccesoDatosException;
import co.agroruta.agroruta360.model.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC de {@link ProductoDao}.
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public class ProductoDaoJdbc implements ProductoDao {

    private static final String SQL_BASE =
            "SELECT id_producto, codigo, nombre, categoria, precio_referencia_kg FROM productos";

    private final ConexionBD conexionBD;

    /**
     * Crea el DAO con la fuente de conexiones que debe usar.
     *
     * @param conexionBD fuente de conexiones
     */
    public ProductoDaoJdbc(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    @Override
    public List<Producto> listarTodos() {
        return consultar(SQL_BASE + " ORDER BY nombre");
    }

    @Override
    public Optional<Producto> buscarPorId(long idProducto) {
        return consultar(SQL_BASE + " WHERE id_producto = ?", idProducto).stream().findFirst();
    }

    private List<Producto> consultar(String sql, Object... parametros) {
        try (Connection conexion = conexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                sentencia.setObject(i + 1, parametros[i]);
            }
            List<Producto> productos = new ArrayList<>();
            try (ResultSet filas = sentencia.executeQuery()) {
                while (filas.next()) {
                    productos.add(new Producto(filas.getLong("id_producto"), filas.getString("codigo"),
                            filas.getString("nombre"), filas.getString("categoria"),
                            filas.getBigDecimal("precio_referencia_kg")));
                }
            }
            return productos;
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudo consultar los productos", excepcion);
        }
    }
}
