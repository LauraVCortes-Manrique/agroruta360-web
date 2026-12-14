<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tituloPagina" value="Error ${pageContext.errorData.statusCode}"/>
<%@ include file="/WEB-INF/vistas/plantilla/encabezado.jspf" %>

<section class="pagina-error">
    <p class="antetitulo">Error ${pageContext.errorData.statusCode}</p>
    <h1>
        <c:choose>
            <c:when test="${pageContext.errorData.statusCode == 404}">No encontramos lo que buscaba</c:when>
            <c:when test="${pageContext.errorData.statusCode == 400}">La solicitud no es válida</c:when>
            <c:otherwise>Algo salió mal</c:otherwise>
        </c:choose>
    </h1>
    <p><c:out value="${requestScope['jakarta.servlet.error.message']}"/></p>
    <a class="boton" href="${pageContext.request.contextPath}/pedidos">Volver a los pedidos</a>
</section>

<%@ include file="/WEB-INF/vistas/plantilla/pie.jspf" %>
