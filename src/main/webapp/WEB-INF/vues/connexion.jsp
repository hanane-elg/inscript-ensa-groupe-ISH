<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="entete.jspf" %>
<c:if test="${not empty erreur}"><p style="color:red"><c:out value="${erreur}"/></p></c:if>
<form method="post" action="<c:url value='/connexion'/>">
  <p>CNE (ou admin) : <input name="identifiant" required></p>
  <p>Mot de passe : <input type="password" name="motDePasse" required></p>
  <p><button>Se connecter</button></p>
</form>
<%@ include file="pied.jspf" %>
