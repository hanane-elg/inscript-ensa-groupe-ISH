<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="entete.jspf" %>
<c:choose>
  <c:when test="${not empty module}">
<%-- /admin/inscrits?code=M231 : la liste des inscrits --%>
<ul>
    <c:forEach var="e" items="${inscrits}">
  <li><c:out value="${e.cne} - ${e.nom} ${e.prenom}"/></li>
    </c:forEach>
</ul>
<p>Places restantes : ${module.places}</p>
<p><a href="<c:url value='/admin/inscrits'/>">Retour à l'administration</a></p>
  </c:when>
  <c:otherwise>
<%-- /admin/inscrits : le tableau de bord --%>
    <c:if test="${not empty flash}">
<p><strong><c:out value="${flash}"/></strong></p>
    </c:if>
<table border="1" cellpadding="6">
<tr><th>Module</th><th>Inscrits</th><th>Places restantes</th><th></th></tr>
    <c:forEach var="l" items="${lignes}">
<tr>
  <td><a href="<c:url value='/admin/inscrits?code=${l.module.code}'/>"><c:out value="${l.module.code}"/></a></td>
  <td>${l.inscrits}</td>
  <td>${l.module.places}</td>
  <td><form method="post" action="<c:url value='/admin/modules/supprimer'/>">
        <input type="hidden" name="code" value="<c:out value='${l.module.code}'/>">
        <button>Supprimer</button></form></td>
</tr>
    </c:forEach>
</table>
<form method="post" action="<c:url value='/admin/maintenance'/>">
  <p>Maintenance : ${applicationScope.maintenance ? 'activée' : 'désactivée'}
  <button>${applicationScope.maintenance ? 'Désactiver' : 'Activer'}</button></p>
</form>
  </c:otherwise>
</c:choose>
<%@ include file="pied.jspf" %>
