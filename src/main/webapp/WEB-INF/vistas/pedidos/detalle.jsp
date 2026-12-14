<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="es_CO"/>
<c:set var="tituloPagina" value="Pedido ${pedido.codigo}"/>
<%@ include file="/WEB-INF/vistas/plantilla/encabezado.jspf" %>

<div class="cabecera-pagina">
    <div>
        <p class="antetitulo"><a class="enlace" href="${pageContext.request.contextPath}/pedidos">← Pedidos</a></p>
        <h1>Pedido <span class="codigo">${pedido.codigo}</span></h1>
    </div>
    <span class="estado grande estado-${pedido.estado}">${pedido.estado.descripcion}</span>
</div>

<jsp:include page="/WEB-INF/vistas/plantilla/mensaje.jsp">
    <jsp:param name="tipo" value="exito"/>
</jsp:include>

<div class="detalle">
    <section class="tarjeta">
        <h2>Carga</h2>
        <dl>
            <dt>Producto</dt><dd><c:out value="${pedido.nombreProducto}"/></dd>
            <dt>Cantidad</dt><dd><fmt:formatNumber value="${pedido.cantidadKg}" maxFractionDigits="2"/> kg</dd>
            <dt>Precio pactado</dt>
            <dd><fmt:formatNumber value="${pedido.precioKg}" type="currency" maxFractionDigits="0"/> por kg</dd>
            <dt>Valor total</dt>
            <dd class="destacado">
                <fmt:formatNumber value="${pedido.calcularValorTotal()}" type="currency" maxFractionDigits="0"/></dd>
        </dl>
    </section>
    <section class="tarjeta">
        <h2>Ruta</h2>
        <dl>
            <dt>Productor</dt><dd><c:out value="${pedido.nombreProductor}"/></dd>
            <dt>Origen</dt><dd><c:out value="${pedido.municipioOrigen}"/></dd>
            <dt>Comprador</dt><dd><c:out value="${pedido.nombreComprador}"/></dd>
            <dt>Destino</dt><dd><c:out value="${pedido.municipioDestino}"/></dd>
            <dt>Recogida</dt><dd>${pedido.fechaRecogida}</dd>
        </dl>
    </section>
</div>

<section class="tarjeta acciones-pedido">
    <h2>Acciones</h2>
    <c:choose>
        <c:when test="${empty estadosPermitidos}">
            <p class="tenue">El pedido está ${pedido.estado.descripcion.toLowerCase()}: ya no cambia de estado.</p>
        </c:when>
        <c:otherwise>
            <form method="post" action="${pageContext.request.contextPath}/pedidos" class="en-linea">
                <input type="hidden" name="accion" value="estado">
                <input type="hidden" name="id" value="${pedido.idPedido}">
                <label for="nuevoEstado">Cambiar estado a</label>
                <select id="nuevoEstado" name="nuevoEstado">
                    <c:forEach var="opcion" items="${estadosPermitidos}">
                        <option value="${opcion}">${opcion.descripcion}</option>
                    </c:forEach>
                </select>
                <button type="submit" class="boton boton-secundario">Actualizar estado</button>
            </form>
        </c:otherwise>
    </c:choose>
    <div class="acciones">
        <c:if test="${pedido.estado == 'PENDIENTE'}">
            <a class="boton boton-secundario"
               href="<c:url value='/pedidos'><c:param name='accion' value='editar'/><c:param name='id' value='${pedido.idPedido}'/></c:url>">Editar datos</a>
        </c:if>
        <c:if test="${pedido.estado.permiteEliminar()}">
            <form method="post" action="${pageContext.request.contextPath}/pedidos" class="en-linea"
                  onsubmit="return confirm('¿Eliminar el pedido ${pedido.codigo}? Esta acción no se puede deshacer.');">
                <input type="hidden" name="accion" value="eliminar">
                <input type="hidden" name="id" value="${pedido.idPedido}">
                <button type="submit" class="boton boton-peligro">Eliminar pedido</button>
            </form>
        </c:if>
    </div>
</section>

<%@ include file="/WEB-INF/vistas/plantilla/pie.jspf" %>
