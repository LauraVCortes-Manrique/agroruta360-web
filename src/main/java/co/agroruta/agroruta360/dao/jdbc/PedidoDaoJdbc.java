package co.agroruta.agroruta360.dao.jdbc;

import co.agroruta.agroruta360.config.ConexionBD;
import co.agroruta.agroruta360.dao.PedidoDao;
import co.agroruta.agroruta360.exception.AccesoDatosException;
import co.agroruta.agroruta360.model.EstadoPedido;
import co.agroruta.agroruta360.model.Pedido;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC de {@link PedidoDao}. Todas las sentencias usan
 * {@link PreparedStatement} con parámetros, lo que evita la inyección SQL, y
 * cada recurso se cierra con {@code try-with-resources}.
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public class PedidoDaoJdbc implements PedidoDao {

    private static final String SQL_CONSULTA_BASE = """
            SELECT p.id_pedido, p.codigo, p.id_productor, p.id_comprador, p.id_producto,
                p.cantidad_kg, p.precio_kg, p.municipio_origen, p.municipio_destino,
                p.fecha_recogida, p.estado, p.fecha_creacion,
                up.nombre_completo AS nombre_productor,
                uc.nombre_completo AS nombre_comprador,
                pr.nombre AS nombre_producto
            FROM pedidos p
            JOIN usuarios up ON up.id_usuario = p.id_productor
            JOIN usuarios uc ON uc.id_usuario = p.id_comprador
            JOIN productos pr ON pr.id_producto = p.id_producto
            """;

    private static final String SQL_ORDEN = " ORDER BY p.fecha_creacion DESC, p.id_pedido DESC";

    private static final String SQL_INSERTAR = """
            INSERT INTO pedidos (codigo, id_productor, id_comprador, id_producto, cantidad_kg, precio_kg,
                municipio_origen, municipio_destino, fecha_recogida, estado)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_ACTUALIZAR = """
            UPDATE pedidos
            SET id_productor = ?, id_comprador = ?, id_producto = ?, cantidad_kg = ?, precio_kg = ?,
                municipio_origen = ?, municipio_destino = ?, fecha_recogida = ?, estado = ?
            WHERE id_pedido = ?
            """;

    private static final String SQL_ACTUALIZAR_ESTADO = "UPDATE pedidos SET estado = ? WHERE id_pedido = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM pedidos WHERE id_pedido = ?";
    private static final String SQL_ULTIMO_CODIGO = "SELECT MAX(codigo) FROM pedidos WHERE codigo LIKE ?";

    private final ConexionBD conexionBD;

    /**
     * Crea el DAO con la fuente de conexiones que debe usar.
     *
     * @param conexionBD fuente de conexiones
     */
    public PedidoDaoJdbc(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    @Override
    public Pedido insertar(Pedido pedido) {
        try (Connection conexion = conexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR,
                        Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, pedido.getCodigo());
            asignarDatosEditables(sentencia, pedido, 2);
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    pedido.setIdPedido(llaves.getLong(1));
                }
            }
            return pedido;
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudo insertar el pedido " + pedido.getCodigo(), excepcion);
        }
    }

    @Override
    public Optional<Pedido> buscarPorId(long idPedido) {
        List<Pedido> resultado = consultar(SQL_CONSULTA_BASE + " WHERE p.id_pedido = ?", idPedido);
        return resultado.stream().findFirst();
    }

    @Override
    public Optional<Pedido> buscarPorCodigo(String codigo) {
        List<Pedido> resultado = consultar(SQL_CONSULTA_BASE + " WHERE p.codigo = ?", codigo);
        return resultado.stream().findFirst();
    }

    @Override
    public List<Pedido> listarTodos() {
        return consultar(SQL_CONSULTA_BASE + SQL_ORDEN);
    }

    @Override
    public List<Pedido> buscar(String texto, EstadoPedido estado) {
        StringBuilder sql = new StringBuilder(SQL_CONSULTA_BASE).append(" WHERE 1 = 1");
        List<Object> parametros = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (LOWER(p.codigo) LIKE ? OR LOWER(pr.nombre) LIKE ?")
                    .append(" OR LOWER(up.nombre_completo) LIKE ? OR LOWER(uc.nombre_completo) LIKE ?)");
            String patron = "%" + texto.trim().toLowerCase() + "%";
            for (int i = 0; i < 4; i++) {
                parametros.add(patron);
            }
        }
        if (estado != null) {
            sql.append(" AND p.estado = ?");
            parametros.add(estado.name());
        }
        sql.append(SQL_ORDEN);
        return consultar(sql.toString(), parametros.toArray());
    }

    @Override
    public boolean actualizar(Pedido pedido) {
        try (Connection conexion = conexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            int siguiente = asignarDatosEditables(sentencia, pedido, 1);
            sentencia.setLong(siguiente, pedido.getIdPedido());
            return sentencia.executeUpdate() == 1;
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudo actualizar el pedido " + pedido.getCodigo(), excepcion);
        }
    }

    @Override
    public boolean actualizarEstado(long idPedido, EstadoPedido estado) {
        try (Connection conexion = conexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
            sentencia.setString(1, estado.name());
            sentencia.setLong(2, idPedido);
            return sentencia.executeUpdate() == 1;
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudo cambiar el estado del pedido " + idPedido, excepcion);
        }
    }

    @Override
    public boolean eliminar(long idPedido) {
        try (Connection conexion = conexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setLong(1, idPedido);
            return sentencia.executeUpdate() == 1;
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudo eliminar el pedido " + idPedido, excepcion);
        }
    }

    @Override
    public Optional<String> buscarUltimoCodigo(String prefijo) {
        try (Connection conexion = conexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_ULTIMO_CODIGO)) {
            sentencia.setString(1, prefijo + "%");
            try (ResultSet filas = sentencia.executeQuery()) {
                return filas.next() ? Optional.ofNullable(filas.getString(1)) : Optional.empty();
            }
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudo consultar el último código de pedido", excepcion);
        }
    }

    private List<Pedido> consultar(String sql, Object... parametros) {
        try (Connection conexion = conexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                sentencia.setObject(i + 1, parametros[i]);
            }
            List<Pedido> pedidos = new ArrayList<>();
            try (ResultSet filas = sentencia.executeQuery()) {
                while (filas.next()) {
                    pedidos.add(mapearFila(filas));
                }
            }
            return pedidos;
        } catch (SQLException excepcion) {
            throw new AccesoDatosException("No se pudo consultar los pedidos", excepcion);
        }
    }

    private int asignarDatosEditables(PreparedStatement sentencia, Pedido pedido, int desde) throws SQLException {
        int indice = desde;
        sentencia.setLong(indice++, pedido.getIdProductor());
        sentencia.setLong(indice++, pedido.getIdComprador());
        sentencia.setLong(indice++, pedido.getIdProducto());
        sentencia.setBigDecimal(indice++, pedido.getCantidadKg());
        sentencia.setBigDecimal(indice++, pedido.getPrecioKg());
        sentencia.setString(indice++, pedido.getMunicipioOrigen());
        sentencia.setString(indice++, pedido.getMunicipioDestino());
        sentencia.setDate(indice++, Date.valueOf(pedido.getFechaRecogida()));
        sentencia.setString(indice++, pedido.getEstado().name());
        return indice;
    }

    private Pedido mapearFila(ResultSet fila) throws SQLException {
        Pedido pedido = new Pedido();
        pedido.setIdPedido(fila.getLong("id_pedido"));
        pedido.setCodigo(fila.getString("codigo"));
        pedido.setIdProductor(fila.getLong("id_productor"));
        pedido.setIdComprador(fila.getLong("id_comprador"));
        pedido.setIdProducto(fila.getLong("id_producto"));
        pedido.setCantidadKg(fila.getBigDecimal("cantidad_kg"));
        pedido.setPrecioKg(fila.getBigDecimal("precio_kg"));
        pedido.setMunicipioOrigen(fila.getString("municipio_origen"));
        pedido.setMunicipioDestino(fila.getString("municipio_destino"));
        pedido.setFechaRecogida(fila.getDate("fecha_recogida").toLocalDate());
        pedido.setEstado(EstadoPedido.valueOf(fila.getString("estado")));
        Timestamp creacion = fila.getTimestamp("fecha_creacion");
        pedido.setFechaCreacion(creacion == null ? null : creacion.toLocalDateTime());
        pedido.setNombreProductor(fila.getString("nombre_productor"));
        pedido.setNombreComprador(fila.getString("nombre_comprador"));
        pedido.setNombreProducto(fila.getString("nombre_producto"));
        return pedido;
    }
}
