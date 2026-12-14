package co.agroruta.agroruta360.web.servlet;

import co.agroruta.agroruta360.exception.PedidoNoEncontradoException;
import co.agroruta.agroruta360.exception.ValidacionException;
import co.agroruta.agroruta360.model.EstadoPedido;
import co.agroruta.agroruta360.model.Pedido;
import co.agroruta.agroruta360.service.PedidoService;
import co.agroruta.agroruta360.web.AplicacionListener;
import co.agroruta.agroruta360.web.formulario.FormularioPedido;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Controlador web del módulo de pedidos (RF04).
 *
 * <ul>
 *   <li><b>GET</b> {@code /pedidos}: lista con filtros (formulario de búsqueda con método GET).</li>
 *   <li><b>GET</b> {@code /pedidos?accion=nuevo}, {@code accion=editar&id=}, {@code accion=ver&id=}: vistas.</li>
 *   <li><b>POST</b> {@code /pedidos} con {@code accion=guardar}, {@code estado} o {@code eliminar}:
 *       inserta, actualiza o elimina, y redirige (patrón Post/Redirect/Get).</li>
 * </ul>
 *
 * @author Laura Valentina Cortés Manrique
 * @since 1.0.0
 */
@WebServlet(name = "PedidoServlet", urlPatterns = "/pedidos")
public class PedidoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String VISTA_LISTA = "/WEB-INF/vistas/pedidos/lista.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/vistas/pedidos/formulario.jsp";
    private static final String VISTA_DETALLE = "/WEB-INF/vistas/pedidos/detalle.jsp";
    private static final String ATRIBUTO_MENSAJE = "mensajeExito";
    private static final int ESTADO_HTTP_DATOS_INVALIDOS = 422;

    private transient PedidoService pedidoService;

    /**
     * Crea el servlet; Tomcat lo instancia al recibir la primera petición.
     */
    public PedidoServlet() {
        super();
    }

    @Override
    public void init() throws ServletException {
        pedidoService = (PedidoService) getServletContext()
                .getAttribute(AplicacionListener.ATRIBUTO_PEDIDO_SERVICE);
        if (pedidoService == null) {
            throw new ServletException("El servicio de pedidos no fue inicializado");
        }
    }

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String accion = valorOVacio(peticion.getParameter("accion"));
        try {
            switch (accion) {
                case "nuevo" -> mostrarFormulario(peticion, respuesta, crearPedidoNuevo(), List.of());
                case "editar" -> mostrarFormulario(peticion, respuesta,
                        pedidoService.consultarPedido(leerId(peticion)), List.of());
                case "ver" -> mostrarDetalle(peticion, respuesta, pedidoService.consultarPedido(leerId(peticion)));
                default -> listar(peticion, respuesta);
            }
        } catch (PedidoNoEncontradoException excepcion) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, excepcion.getMessage());
        } catch (NumberFormatException excepcion) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identificador de pedido no válido");
        }
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String accion = valorOVacio(peticion.getParameter("accion"));
        try {
            switch (accion) {
                case "guardar" -> guardar(peticion, respuesta);
                case "estado" -> cambiarEstado(peticion, respuesta);
                case "eliminar" -> eliminar(peticion, respuesta);
                default -> respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción no reconocida");
            }
        } catch (PedidoNoEncontradoException excepcion) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, excepcion.getMessage());
        } catch (NumberFormatException excepcion) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identificador de pedido no válido");
        }
    }

    private void listar(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String texto = valorOVacio(peticion.getParameter("texto")).trim();
        EstadoPedido estado = leerEstadoOpcional(peticion.getParameter("estado"));
        List<Pedido> pedidos = pedidoService.buscarPedidos(texto, estado);
        BigDecimal valorTotal = pedidos.stream()
                .map(Pedido::calcularValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        peticion.setAttribute("pedidos", pedidos);
        peticion.setAttribute("valorTotal", valorTotal);
        peticion.setAttribute("estados", EstadoPedido.values());
        peticion.setAttribute("textoBuscado", texto);
        peticion.setAttribute("estadoBuscado", estado);
        peticion.getRequestDispatcher(VISTA_LISTA).forward(peticion, respuesta);
    }

    private void mostrarFormulario(HttpServletRequest peticion, HttpServletResponse respuesta, Pedido pedido,
            List<String> errores) throws ServletException, IOException {
        peticion.setAttribute("pedido", pedido);
        peticion.setAttribute("errores", errores);
        peticion.setAttribute("productores", pedidoService.listarProductores());
        peticion.setAttribute("compradores", pedidoService.listarCompradores());
        peticion.setAttribute("productos", pedidoService.listarProductos());
        peticion.setAttribute("fechaMinima", LocalDate.now());
        peticion.getRequestDispatcher(VISTA_FORMULARIO).forward(peticion, respuesta);
    }

    private void mostrarDetalle(HttpServletRequest peticion, HttpServletResponse respuesta, Pedido pedido)
            throws ServletException, IOException {
        List<EstadoPedido> estadosPermitidos = Arrays.stream(EstadoPedido.values())
                .filter(pedido.getEstado()::puedeCambiarA)
                .toList();
        peticion.setAttribute("pedido", pedido);
        peticion.setAttribute("estadosPermitidos", estadosPermitidos);
        peticion.getRequestDispatcher(VISTA_DETALLE).forward(peticion, respuesta);
    }

    private void guardar(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        FormularioPedido formulario = FormularioPedido.desdePeticion(peticion);
        Pedido pedido = formulario.getPedido();
        try {
            if (!formulario.getErrores().isEmpty()) {
                throw new ValidacionException(formulario.getErrores());
            }
            boolean esNuevo = pedido.getIdPedido() == null;
            Pedido guardado = esNuevo ? pedidoService.registrarPedido(pedido) : pedidoService.actualizarPedido(pedido);
            String mensaje = esNuevo
                    ? "Pedido " + guardado.getCodigo() + " registrado correctamente."
                    : "Pedido " + guardado.getCodigo() + " actualizado correctamente.";
            redirigirConMensaje(peticion, respuesta, "/pedidos?accion=ver&id=" + guardado.getIdPedido(), mensaje);
        } catch (ValidacionException excepcion) {
            respuesta.setStatus(ESTADO_HTTP_DATOS_INVALIDOS);
            mostrarFormulario(peticion, respuesta, pedido, excepcion.getErrores());
        }
    }

    private void cambiarEstado(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        long idPedido = leerId(peticion);
        EstadoPedido nuevoEstado = leerEstadoOpcional(peticion.getParameter("nuevoEstado"));
        String destino = "/pedidos?accion=ver&id=" + idPedido;
        if (nuevoEstado == null) {
            redirigirConMensaje(peticion, respuesta, destino, "Seleccione un estado.");
            return;
        }
        try {
            Pedido pedido = pedidoService.cambiarEstado(idPedido, nuevoEstado);
            redirigirConMensaje(peticion, respuesta, destino, "El pedido " + pedido.getCodigo() + " ahora está "
                    + pedido.getEstado().getDescripcion().toLowerCase() + ".");
        } catch (ValidacionException excepcion) {
            redirigirConMensaje(peticion, respuesta, destino, excepcion.getMessage());
        }
    }

    private void eliminar(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        long idPedido = leerId(peticion);
        Pedido pedido = pedidoService.consultarPedido(idPedido);
        try {
            pedidoService.eliminarPedido(idPedido);
            redirigirConMensaje(peticion, respuesta, "/pedidos", "Pedido " + pedido.getCodigo() + " eliminado.");
        } catch (ValidacionException excepcion) {
            redirigirConMensaje(peticion, respuesta, "/pedidos?accion=ver&id=" + idPedido, excepcion.getMessage());
        }
    }

    private void redirigirConMensaje(HttpServletRequest peticion, HttpServletResponse respuesta, String ruta,
            String mensaje) throws IOException {
        peticion.getSession().setAttribute(ATRIBUTO_MENSAJE, mensaje);
        respuesta.sendRedirect(peticion.getContextPath() + ruta);
    }

    private static Pedido crearPedidoNuevo() {
        Pedido pedido = new Pedido();
        pedido.setFechaRecogida(LocalDate.now().plusDays(1));
        return pedido;
    }

    private static long leerId(HttpServletRequest peticion) {
        String valor = peticion.getParameter("id");
        if (valor == null) {
            throw new NumberFormatException("Falta el parámetro id");
        }
        return Long.parseLong(valor.trim());
    }

    private static EstadoPedido leerEstadoOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return EstadoPedido.valueOf(valor.trim());
        } catch (IllegalArgumentException excepcion) {
            return null;
        }
    }

    private static String valorOVacio(String valor) {
        return valor == null ? "" : valor;
    }
}
