package co.agroruta.agroruta360.model;

import java.math.BigDecimal;

/**
 * Producto agrícola que se transporta en los pedidos.
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public class Producto {

    private final long idProducto;
    private final String codigo;
    private final String nombre;
    private final String categoria;
    private final BigDecimal precioReferenciaKg;

    /**
     * Crea un producto con todos sus datos.
     *
     * @param idProducto         identificador en la base de datos
     * @param codigo             código interno, por ejemplo {@code PRD-001}
     * @param nombre             nombre comercial
     * @param categoria          categoría (café, frutas…)
     * @param precioReferenciaKg precio de referencia por kilogramo
     */
    public Producto(long idProducto, String codigo, String nombre, String categoria,
            BigDecimal precioReferenciaKg) {
        this.idProducto = idProducto;
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precioReferenciaKg = precioReferenciaKg;
    }

    /**
     * Devuelve el identificador.
     *
     * @return identificador del producto
     */
    public long getIdProducto() {
        return idProducto;
    }

    /**
     * Devuelve el código.
     *
     * @return código interno
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Devuelve el nombre.
     *
     * @return nombre comercial
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Devuelve la categoría.
     *
     * @return categoría del producto
     */
    public String getCategoria() {
        return categoria;
    }

    /**
     * Devuelve el precio de referencia.
     *
     * @return precio por kilogramo en pesos colombianos
     */
    public BigDecimal getPrecioReferenciaKg() {
        return precioReferenciaKg;
    }
}
