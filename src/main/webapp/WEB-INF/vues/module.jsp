<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="entete.jspf" %>
<ul>
  <li>Filière : <c:out value="${module.filiere}"/></li>
  <li>Semestre : S${module.semestre}</li>
  <li>Places restantes : ${module.places}<c:if test="${module.complet}"> (complet)</c:if></li>
</ul>
<c:if test="${not empty sessionScope.cne and not module.complet}">
<form method="post" action="<c:url value='/etudiant/panier'/>">
  <input type="hidden" name="action" value="ajouter">
  <input type="hidden" name="code" value="<c:out value='${module.code}'/>">
  <button>Ajouter à mon panier</button>
</form>
</c:if>
<p><a href="<c:url value='/modules'/>">Retour au catalogue</a></p>
<%@ include file="pied.jspf" %>
