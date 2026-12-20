<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="entete.jspf" %>
<c:if test="${not empty erreurs}"><p style="color:red">Le formulaire contient ${erreurs.size()} erreur(s).</p></c:if>
<form method="post" action="<c:url value='/admin/modules/nouveau'/>">
  <p>Code : <input name="code" value="<c:out value='${param.code}'/>">
     <span style="color:red"><c:out value="${erreurs.code}"/></span></p>
  <p>Intitulé : <input name="intitule" value="<c:out value='${param.intitule}'/>">
     <span style="color:red"><c:out value="${erreurs.intitule}"/></span></p>
  <p>Filière (GI ou GM) : <input name="filiere" value="<c:out value='${param.filiere}'/>">
     <span style="color:red"><c:out value="${erreurs.filiere}"/></span></p>
  <p>Semestre : <input name="semestre" value="<c:out value='${param.semestre}'/>">
     <span style="color:red"><c:out value="${erreurs.semestre}"/></span></p>
  <p>Places : <input name="places" value="<c:out value='${param.places}'/>">
     <span style="color:red"><c:out value="${erreurs.places}"/></span></p>
  <p><button>Créer</button></p>
</form>
<%@ include file="pied.jspf" %>
