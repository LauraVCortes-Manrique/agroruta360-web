package co.agroruta.agroruta360.service;

import co.agroruta.agroruta360.dao.PedidoDao;
import co.agroruta.agroruta360.dao.ProductoDao;
import co.agroruta.agroruta360.dao.UsuarioDao;
import co.agroruta.agroruta360.exception.PedidoNoEncontradoException;
import co.agroruta.agroruta360.exception.ValidacionException;
import co.agroruta.agroruta360.model.EstadoPedido;
import co.agroruta.agroruta360.model.Pedido;
import co.agroruta.agroruta360.model.Producto;
import co.agroruta.agroruta360.model.RolUsuario;
import co.agroruta.agroruta360.model.Usuario;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de {@link PedidoService}: aplica las reglas de negocio y
 * delega la persistencia en los DAO.
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
public class PedidoServiceImpl implements PedidoService {

    private static final String PREFIJO_CODIGO = "PED-";
    private static final BigDecimal CANTIDAD_MAXIMA_KG = new BigDecimal("10000");
    private static final int LONGITUD_MAXIMA_MUNICIPIO = 60;

    private final PedidoDao pedidoDao;
    private final UsuarioDao usuarioDao;
    private final ProductoDao productoDao;
    private final Clock reloj;

    /**
     * Crea el servicio con sus dependencias y el reloj del sistema.
     *
     * @param pedidoDao   acceso a pedidos
     * @param usuarioDao  acceso a usuarios
     * @param productoDao acceso a productos
     */
    public PedidoServiceImpl(PedidoDao pedidoDao, UsuarioDao usuarioDao, ProductoDao productoDao) {
        this(pedidoDao, usuarioDao, productoDao, Clock.systemDefaultZone());
    }

    /**
     * Crea el servicio con un reloj específico (útil en pruebas).
     *
     * @param pedidoDao   acceso a pedidos
     * @param usuarioDao  acceso a usuarios
     * @param productoDao acceso a productos
     * @param reloj       reloj para obtener la fecha actual
     */
    public PedidoServiceImpl(PedidoDao pedidoDao, UsuarioDao usuarioDao, ProductoDao productoDao, Clock reloj) {
        this.pedidoDao = pedidoDao;
        this.usuarioDao = usuarioDao;
        this.productoDao = productoDao;
        this.reloj = reloj;
    }

    @Override
    public Pedido registrarPedido(Pedido pedido) {
        validarDatos(pedido, true);
        pedido.setEstado(EstadoPedido.PENDIENTE);
        pedido.setCodigo(generarCodigo());
        return pedidoDao.insertar(pedido);
    }

    @Override
    public Pedido consultarPedido(long idPedido) {
        return pedidoDao.buscarPorId(idPedido)
                .orElseThrow(() -> new PedidoNoEncontradoException("el identificador " + idPedido));
    }

    @Override
    public Pedido consultarPorCodigo(String codigo) {
        String codigoNormalizado = codigo == null ? "" : codigo.trim().toUpperCase();
        return pedidoDao.buscarPorCodigo(codigoNormalizado)
                .orElseThrow(() -> new PedidoNoEncontradoException("el código " + codigoNormalizado));
    }

    @Override
    public List<Pedido> listarPedidos() {
        return pedidoDao.listarTodos();
    }

    @Override
    public List<Pedido> buscarPedidos(String texto, EstadoPedido estado) {
        return pedidoDao.buscar(texto, estado);
    }

    @Override
    public Pedido actualizarPedido(Pedido pedido) {
        Pedido actual = consultarPedido(pedido.getIdPedido());
        if (actual.getEstado() != EstadoPedido.PENDIENTE) {
            throw new ValidacionException("Solo se pueden editar pedidos pendientes; el pedido "
                    + actual.getCodigo() + " está " + actual.getEstado().getDescripcion().toLowerCase() + ".");
        }
        validarDatos(pedido, false);
        pedido.setCodigo(actual.getCodigo());
        pedido.setEstado(actual.getEstado());
        pedidoDao.actualizar(pedido);
        return consultarPedido(pedido.getIdPedido());
    }

    @Override
    public Pedido cambiarEstado(long idPedido, EstadoPedido nuevoEstado) {
        Pedido pedido = consultarPedido(idPedido);
        if (!pedido.getEstado().puedeCambiarA(nuevoEstado)) {
            throw new ValidacionException("El pedido " + pedido.getCodigo() + " no puede pasar de "
                    + pedido.getEstado().getDescripcion() + " a " + nuevoEstado.getDescripcion() + ".");
        }
        pedidoDao.actualizarEstado(idPedido, nuevoEstado);
        return consultarPedido(idPedido);
    }

    @Override
    public void eliminarPedido(long idPedido) {
        Pedido pedido = consultarPedido(idPedido);
        if (!pedido.getEstado().permiteEliminar()) {
            throw new ValidacionException("El pedido " + pedido.getCodigo() + " está "
                    + pedido.getEstado().getDescripcion().toLowerCase()
                    + "; solo se eliminan pedidos pendientes o cancelados.");
        }
        pedidoDao.eliminar(idPedido);
    }

    @Override
    public List<Usuario> listarProductores() {
        return usuarioDao.listarPorRol(RolUsuario.PRODUCTOR);
    }

    @Override
    public List<Usuario> listarCompradores() {
        return usuarioDao.listarPorRol(RolUsuario.COMPRADOR);
    }

    @Override
    public List<Producto> listarProductos() {
        return productoDao.listarTodos();
    }

    private void validarDatos(Pedido pedido, boolean esNuevo) {
        List<String> errores = new ArrayList<>();
        validarUsuario(pedido.getIdProductor(), RolUsuario.PRODUCTOR, "El productor", errores);
        validarUsuario(pedido.getIdComprador(), RolUsuario.COMPRADOR, "El comprador", errores);
        if (productoDao.buscarPorId(pedido.getIdProducto()).isEmpty()) {
            errores.add("El producto seleccionado no existe.");
        }
        if (pedido.getCantidadKg() == null || pedido.getCantidadKg().signum() <= 0) {
            errores.add("La cantidad debe ser mayor que cero.");
        } else if (pedido.getCantidadKg().compareTo(CANTIDAD_MAXIMA_KG) > 0) {
            errores.add("La cantidad no puede superar " + CANTIDAD_MAXIMA_KG + " kg (capacidad de un camión).");
        }
        if (pedido.getPrecioKg() == null || pedido.getPrecioKg().signum() <= 0) {
            errores.add("El precio por kilogramo debe ser mayor que cero.");
        }
        validarMunicipio(pedido.getMunicipioOrigen(), "El municipio de origen", errores);
        validarMunicipio(pedido.getMunicipioDestino(), "El municipio de destino", errores);
        if (pedido.getFechaRecogida() == null) {
            errores.add("La fecha de recogida es obligatoria.");
        } else if (esNuevo && pedido.getFechaRecogida().isBefore(LocalDate.now(reloj))) {
            errores.add("La fecha de recogida no puede ser anterior a hoy.");
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }

    private void validarUsuario(long idUsuario, RolUsuario rolEsperado, String etiqueta, List<String> errores) {
        usuarioDao.buscarPorId(idUsuario).ifPresentOrElse(
                usuario -> {
                    if (usuario.getRol() != rolEsperado) {
                        errores.add(etiqueta + " seleccionado no tiene el rol "
                                + rolEsperado.name().toLowerCase() + ".");
                    }
                },
                () -> errores.add(etiqueta + " seleccionado no existe."));
    }

    private void validarMunicipio(String municipio, String etiqueta, List<String> errores) {
        if (municipio == null || municipio.isBlank()) {
            errores.add(etiqueta + " es obligatorio.");
        } else if (municipio.length() > LONGITUD_MAXIMA_MUNICIPIO) {
            errores.add(etiqueta + " admite máximo " + LONGITUD_MAXIMA_MUNICIPIO + " caracteres.");
        }
    }

    private String generarCodigo() {
        String prefijo = PREFIJO_CODIGO + LocalDate.now(reloj).getYear() + "-";
        int consecutivo = pedidoDao.buscarUltimoCodigo(prefijo)
                .map(ultimo -> Integer.parseInt(ultimo.substring(prefijo.length())) + 1)
                .orElse(1);
        return String.format("%s%04d", prefijo, consecutivo);
    }
}
