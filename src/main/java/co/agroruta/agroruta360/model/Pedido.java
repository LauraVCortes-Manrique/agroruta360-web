package co.agroruta.agroruta360.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Pedido de transporte de un producto agrícola desde la finca de un productor
 * hasta un comprador (requisito RF04 Gestionar pedidos).
 *
 * <p>Corresponde a la tabla {@code pedidos}. Los campos de nombre se llenan
 * al consultar, con los datos de las tablas relacionadas.</p>
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public class Pedido {

    private Long idPedido;
    private String codigo;
    private long idProductor;
    private long idComprador;
    private long idProducto;
    private BigDecimal cantidadKg;
    private BigDecimal precioKg;
    private String municipioOrigen;
    private String municipioDestino;
    private LocalDate fechaRecogida;
    private EstadoPedido estado;
    private LocalDateTime fechaCreacion;
    private String nombreProductor;
    private String nombreComprador;
    private String nombreProducto;

    /**
     * Crea un pedido vacío en estado pendiente, listo para llenar sus datos.
     */
    public Pedido() {
        this.estado = EstadoPedido.PENDIENTE;
    }

    /**
     * Calcula el valor del pedido: cantidad por precio, redondeado a pesos.
     *
     * @return valor total en pesos colombianos, o cero si faltan datos
     */
    public BigDecimal calcularValorTotal() {
        if (cantidadKg == null || precioKg == null) {
            return BigDecimal.ZERO;
        }
        return cantidadKg.multiply(precioKg).setScale(0, RoundingMode.HALF_UP);
    }

    /**
     * Devuelve el dato: identificador en la base de datos (nulo si aún no se ha guardado).
     *
     * @return identificador en la base de datos (nulo si aún no se ha guardado)
     */
    public Long getIdPedido() {
        return idPedido;
    }

    /**
     * Asigna el dato: identificador en la base de datos (nulo si aún no se ha guardado).
     *
     * @param idPedido identificador en la base de datos (nulo si aún no se ha guardado)
     */
    public void setIdPedido(Long idPedido) {
        this.idPedido = idPedido;
    }

    /**
     * Devuelve el dato: código único con el formato PED-AAAA-NNNN.
     *
     * @return código único con el formato PED-AAAA-NNNN
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Asigna el dato: código único con el formato PED-AAAA-NNNN.
     *
     * @param codigo código único con el formato PED-AAAA-NNNN
     */
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    /**
     * Devuelve el dato: identificador del productor.
     *
     * @return identificador del productor
     */
    public long getIdProductor() {
        return idProductor;
    }

    /**
     * Asigna el dato: identificador del productor.
     *
     * @param idProductor identificador del productor
     */
    public void setIdProductor(long idProductor) {
        this.idProductor = idProductor;
    }

    /**
     * Devuelve el dato: identificador del comprador.
     *
     * @return identificador del comprador
     */
    public long getIdComprador() {
        return idComprador;
    }

    /**
     * Asigna el dato: identificador del comprador.
     *
     * @param idComprador identificador del comprador
     */
    public void setIdComprador(long idComprador) {
        this.idComprador = idComprador;
    }

    /**
     * Devuelve el dato: identificador del producto.
     *
     * @return identificador del producto
     */
    public long getIdProducto() {
        return idProducto;
    }

    /**
     * Asigna el dato: identificador del producto.
     *
     * @param idProducto identificador del producto
     */
    public void setIdProducto(long idProducto) {
        this.idProducto = idProducto;
    }

    /**
     * Devuelve el dato: cantidad en kilogramos.
     *
     * @return cantidad en kilogramos
     */
    public BigDecimal getCantidadKg() {
        return cantidadKg;
    }

    /**
     * Asigna el dato: cantidad en kilogramos.
     *
     * @param cantidadKg cantidad en kilogramos
     */
    public void setCantidadKg(BigDecimal cantidadKg) {
        this.cantidadKg = cantidadKg;
    }

    /**
     * Devuelve el dato: precio pactado por kilogramo.
     *
     * @return precio pactado por kilogramo
     */
    public BigDecimal getPrecioKg() {
        return precioKg;
    }

    /**
     * Asigna el dato: precio pactado por kilogramo.
     *
     * @param precioKg precio pactado por kilogramo
     */
    public void setPrecioKg(BigDecimal precioKg) {
        this.precioKg = precioKg;
    }

    /**
     * Devuelve el dato: municipio donde se recoge la carga.
     *
     * @return municipio donde se recoge la carga
     */
    public String getMunicipioOrigen() {
        return municipioOrigen;
    }

    /**
     * Asigna el dato: municipio donde se recoge la carga.
     *
     * @param municipioOrigen municipio donde se recoge la carga
     */
    public void setMunicipioOrigen(String municipioOrigen) {
        this.municipioOrigen = municipioOrigen;
    }

    /**
     * Devuelve el dato: municipio donde se entrega la carga.
     *
     * @return municipio donde se entrega la carga
     */
    public String getMunicipioDestino() {
        return municipioDestino;
    }

    /**
     * Asigna el dato: municipio donde se entrega la carga.
     *
     * @param municipioDestino municipio donde se entrega la carga
     */
    public void setMunicipioDestino(String municipioDestino) {
        this.municipioDestino = municipioDestino;
    }

    /**
     * Devuelve el dato: fecha programada de recogida.
     *
     * @return fecha programada de recogida
     */
    public LocalDate getFechaRecogida() {
        return fechaRecogida;
    }

    /**
     * Asigna el dato: fecha programada de recogida.
     *
     * @param fechaRecogida fecha programada de recogida
     */
    public void setFechaRecogida(LocalDate fechaRecogida) {
        this.fechaRecogida = fechaRecogida;
    }

    /**
     * Devuelve el dato: estado actual.
     *
     * @return estado actual
     */
    public EstadoPedido getEstado() {
        return estado;
    }

    /**
     * Asigna el dato: estado actual.
     *
     * @param estado estado actual
     */
    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    /**
     * Devuelve el dato: fecha y hora de registro.
     *
     * @return fecha y hora de registro
     */
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    /**
     * Asigna el dato: fecha y hora de registro.
     *
     * @param fechaCreacion fecha y hora de registro
     */
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    /**
     * Devuelve el dato: nombre del productor (solo lectura, viene de la consulta).
     *
     * @return nombre del productor (solo lectura, viene de la consulta)
     */
    public String getNombreProductor() {
        return nombreProductor;
    }

    /**
     * Asigna el dato: nombre del productor (solo lectura, viene de la consulta).
     *
     * @param nombreProductor nombre del productor (solo lectura, viene de la consulta)
     */
    public void setNombreProductor(String nombreProductor) {
        this.nombreProductor = nombreProductor;
    }

    /**
     * Devuelve el dato: nombre del comprador (solo lectura, viene de la consulta).
     *
     * @return nombre del comprador (solo lectura, viene de la consulta)
     */
    public String getNombreComprador() {
        return nombreComprador;
    }

    /**
     * Asigna el dato: nombre del comprador (solo lectura, viene de la consulta).
     *
     * @param nombreComprador nombre del comprador (solo lectura, viene de la consulta)
     */
    public void setNombreComprador(String nombreComprador) {
        this.nombreComprador = nombreComprador;
    }

    /**
     * Devuelve el dato: nombre del producto (solo lectura, viene de la consulta).
     *
     * @return nombre del producto (solo lectura, viene de la consulta)
     */
    public String getNombreProducto() {
        return nombreProducto;
    }

    /**
     * Asigna el dato: nombre del producto (solo lectura, viene de la consulta).
     *
     * @param nombreProducto nombre del producto (solo lectura, viene de la consulta)
     */
    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Pedido pedido)) {
            return false;
        }
        return Objects.equals(codigo, pedido.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(codigo);
    }

    @Override
    public String toString() {
        return "Pedido{codigo='" + codigo + "', estado=" + estado + ", cantidadKg=" + cantidadKg
                + ", valorTotal=" + calcularValorTotal() + "}";
    }
}
