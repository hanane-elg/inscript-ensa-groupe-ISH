<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="entete.jspf" %>
<c:if test="${not empty flash}"><p><strong><c:out value="${flash}"/></strong></p></c:if>
<p>CNE <c:out value="${etudiant.cne}"/>, filière <c:out value="${etudiant.filiere}"/></p>
<h2>Inscriptions (${inscriptions.size()})</h2>
<ul>
<c:forEach var="m" items="${inscriptions}">
  <li><c:out value="${m.code} - ${m.intitule}"/> (S${m.semestre})</li>
</c:forEach>
</ul>
<h2>S'inscrire à tout un semestre</h2>
<c:forEach var="s" items="${semestres}">
<form style="display:inline" method="post" action="<c:url value='/etudiant/semestre'/>">
  <input type="hidden" name="semestre" value="${s}">
  <button>Semestre ${s}</button></form>
</c:forEach>
<p>Panier : ${taillePanier} module(s). Étudiants connectés : ${applicationScope.connectes}</p>
<p><small>Session <c:out value="${pageContext.session.id}"/>, expire après ${pageContext.session.maxInactiveInterval} s d'inactivité</small></p>
<%@ include file="pied.jspf" %>
