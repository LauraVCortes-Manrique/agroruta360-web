<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="esNuevo" value="${empty pedido.idPedido}"/>
<c:set var="tituloPagina" value="${esNuevo ? 'Nuevo pedido' : 'Editar pedido'}"/>
<%@ include file="/WEB-INF/vistas/plantilla/encabezado.jspf" %>

<div class="cabecera-pagina">
    <div>
        <p class="antetitulo"><a class="enlace" href="${pageContext.request.contextPath}/pedidos">← Pedidos</a></p>
        <h1>${esNuevo ? 'Registrar pedido' : 'Editar pedido ' += pedido.codigo}</h1>
    </div>
</div>

<c:if test="${not empty errores}">
    <div class="aviso error" role="alert">
        <strong>No se pudo guardar. Revise:</strong>
        <ul>
            <c:forEach var="error" items="${errores}">
                <li><c:out value="${error}"/></li>
            </c:forEach>
        </ul>
    </div>
</c:if>

<%-- Formulario de registro y edición: usa el método POST porque modifica datos --%>
<form class="formulario" method="post" action="${pageContext.request.contextPath}/pedidos" novalidate>
    <input type="hidden" name="accion" value="guardar">
    <c:if test="${not esNuevo}">
        <input type="hidden" name="idPedido" value="${pedido.idPedido}">
    </c:if>

    <fieldset>
        <legend>Quién envía y quién recibe</legend>
        <div class="fila">
            <div class="campo">
                <label for="idProductor">Productor</label>
                <select id="idProductor" name="idProductor" required>
                    <option value="">Seleccione…</option>
                    <c:forEach var="productor" items="${productores}">
                        <option value="${productor.idUsuario}"
                            ${productor.idUsuario == pedido.idProductor ? 'selected' : ''}>
                            <c:out value="${productor.nombreCompleto}"/> (<c:out value="${productor.municipio}"/>)
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="campo">
                <label for="idComprador">Comprador</label>
                <select id="idComprador" name="idComprador" required>
                    <option value="">Seleccione…</option>
                    <c:forEach var="comprador" items="${compradores}">
                        <option value="${comprador.idUsuario}"
                            ${comprador.idUsuario == pedido.idComprador ? 'selected' : ''}>
                            <c:out value="${comprador.nombreCompleto}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
        </div>
    </fieldset>

    <fieldset>
        <legend>Carga</legend>
        <div class="fila">
            <div class="campo">
                <label for="idProducto">Producto</label>
                <select id="idProducto" name="idProducto" required>
                    <option value="">Seleccione…</option>
                    <c:forEach var="producto" items="${productos}">
                        <option value="${producto.idProducto}"
                            ${producto.idProducto == pedido.idProducto ? 'selected' : ''}>
                            <c:out value="${producto.nombre}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="campo">
                <label for="cantidadKg">Cantidad (kg)</label>
                <input type="number" id="cantidadKg" name="cantidadKg" min="0.01" max="10000" step="0.01"
                       value="${pedido.cantidadKg}" required>
            </div>
            <div class="campo">
                <label for="precioKg">Precio pactado por kg (COP)</label>
                <input type="number" id="precioKg" name="precioKg" min="1" step="0.01"
                       value="${pedido.precioKg}" required>
            </div>
        </div>
    </fieldset>

    <fieldset>
        <legend>Ruta y fecha</legend>
        <div class="fila">
            <div class="campo">
                <label for="municipioOrigen">Municipio de origen</label>
                <input type="text" id="municipioOrigen" name="municipioOrigen" maxlength="60"
                       value="${fn:escapeXml(pedido.municipioOrigen)}" list="municipios" required>
            </div>
            <div class="campo">
                <label for="municipioDestino">Municipio de destino</label>
                <input type="text" id="municipioDestino" name="municipioDestino" maxlength="60"
                       value="${fn:escapeXml(pedido.municipioDestino)}" list="municipios" required>
            </div>
            <div class="campo">
                <label for="fechaRecogida">Fecha de recogida</label>
                <input type="date" id="fechaRecogida" name="fechaRecogida" value="${pedido.fechaRecogida}"
                       ${esNuevo ? 'min=' += fechaMinima : ''} required>
            </div>
        </div>
        <datalist id="municipios">
            <option value="Manizales"><option value="Chinchiná"><option value="Villamaría">
            <option value="Palestina"><option value="Neira"><option value="Pereira"><option value="Armenia">
        </datalist>
    </fieldset>

    <div class="acciones">
        <button type="submit" class="boton">${esNuevo ? 'Registrar pedido' : 'Guardar cambios'}</button>
        <a class="boton boton-secundario" href="${pageContext.request.contextPath}/pedidos">Cancelar</a>
    </div>
</form>

<%@ include file="/WEB-INF/vistas/plantilla/pie.jspf" %>
