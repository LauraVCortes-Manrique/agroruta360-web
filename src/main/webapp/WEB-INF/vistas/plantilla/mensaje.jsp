<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Muestra una sola vez el mensaje guardado en la sesión después de una redirección --%>
<c:if test="${not empty sessionScope.mensajeExito}">
    <div class="aviso ${param.tipo}" role="status">
        <c:out value="${sessionScope.mensajeExito}"/>
    </div>
    <c:remove var="mensajeExito" scope="session"/>
</c:if>
