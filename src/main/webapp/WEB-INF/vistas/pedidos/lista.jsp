<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<fmt:setLocale value="es_CO"/>
<c:set var="tituloPagina" value="Pedidos"/>
<%@ include file="/WEB-INF/vistas/plantilla/encabezado.jspf" %>

<div class="cabecera-pagina">
    <div>
        <p class="antetitulo">Módulo de pedidos · RF04</p>
        <h1>Pedidos de transporte</h1>
    </div>
    <a class="boton" href="<c:url value='/pedidos'><c:param name='accion' value='nuevo'/></c:url>">+ Nuevo pedido</a>
</div>

<jsp:include page="/WEB-INF/vistas/plantilla/mensaje.jsp">
    <jsp:param name="tipo" value="exito"/>
</jsp:include>

<%-- Formulario de búsqueda: usa el método GET, así la búsqueda queda en la URL --%>
<form class="filtros" method="get" action="${pageContext.request.contextPath}/pedidos" role="search">
    <div class="campo">
        <label for="texto">Buscar</label>
        <input type="search" id="texto" name="texto" value="${fn:escapeXml(textoBuscado)}"
               placeholder="Código, producto, productor o comprador">
    </div>
    <div class="campo">
        <label for="estado">Estado</label>
        <select id="estado" name="estado">
            <option value="">Todos</option>
            <c:forEach var="opcion" items="${estados}">
                <option value="${opcion}" ${opcion == estadoBuscado ? 'selected' : ''}>${opcion.descripcion}</option>
            </c:forEach>
        </select>
    </div>
    <button type="submit" class="boton boton-secundario">Filtrar</button>
    <c:if test="${not empty textoBuscado or not empty estadoBuscado}">
        <a class="enlace" href="${pageContext.request.contextPath}/pedidos">Quitar filtros</a>
    </c:if>
</form>

<div class="resumen">
    <div><span class="cifra">${pedidos.size()}</span> pedidos</div>
    <div><span class="cifra"><fmt:formatNumber value="${valorTotal}" type="currency" maxFractionDigits="0"/></span>
        en carga</div>
</div>

<c:choose>
    <c:when test="${empty pedidos}">
        <p class="vacio">No hay pedidos que coincidan con la búsqueda.</p>
    </c:when>
    <c:otherwise>
        <div class="tabla-scroll">
            <table class="tabla">
                <caption class="oculto">Listado de pedidos</caption>
                <thead>
                <tr>
                    <th scope="col">Código</th>
                    <th scope="col">Producto</th>
                    <th scope="col">Productor → Comprador</th>
                    <th scope="col">Ruta</th>
                    <th scope="col" class="num">Kg</th>
                    <th scope="col" class="num">Valor</th>
                    <th scope="col">Recogida</th>
                    <th scope="col">Estado</th>
                    <th scope="col"><span class="oculto">Acciones</span></th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="pedido" items="${pedidos}">
                    <tr>
                        <td><a href="<c:url value='/pedidos'><c:param name='accion' value='ver'/><c:param name='id' value='${pedido.idPedido}'/></c:url>"
                               class="codigo">${pedido.codigo}</a></td>
                        <td><c:out value="${pedido.nombreProducto}"/></td>
                        <td><c:out value="${pedido.nombreProductor}"/><br>
                            <span class="tenue">→ <c:out value="${pedido.nombreComprador}"/></span></td>
                        <td><c:out value="${pedido.municipioOrigen}"/> → <c:out value="${pedido.municipioDestino}"/></td>
                        <td class="num"><fmt:formatNumber value="${pedido.cantidadKg}" maxFractionDigits="2"/></td>
                        <td class="num"><fmt:formatNumber value="${pedido.calcularValorTotal()}" type="currency"
                                                          maxFractionDigits="0"/></td>
                        <td>${pedido.fechaRecogida}</td>
                        <td><span class="estado estado-${pedido.estado}">${pedido.estado.descripcion}</span></td>
                        <td class="acciones-fila">
                            <c:if test="${pedido.estado == 'PENDIENTE'}">
                                <a href="<c:url value='/pedidos'><c:param name='accion' value='editar'/><c:param name='id' value='${pedido.idPedido}'/></c:url>">Editar</a>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/vistas/plantilla/pie.jspf" %>
