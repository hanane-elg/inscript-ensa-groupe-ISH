<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="entete.jspf" %>
<c:if test="${not empty flash}"><p><strong><c:out value="${flash}"/></strong></p></c:if>
<c:choose>
<c:when test="${empty modules}">
  <p>Panier vide : ajoutez des modules depuis le <a href="<c:url value='/modules'/>">catalogue</a>.</p>
</c:when>
<c:otherwise>
<ul>
<c:forEach var="m" items="${modules}">
  <li><c:out value="${m.code} - ${m.intitule}"/>
    <form style="display:inline" method="post" action="<c:url value='/etudiant/panier'/>">
      <input type="hidden" name="action" value="retirer">
      <input type="hidden" name="code" value="<c:out value='${m.code}'/>">
      <button>Retirer</button></form></li>
</c:forEach>
</ul>
<form method="post" action="<c:url value='/etudiant/panier'/>">
  <input type="hidden" name="action" value="valider"><button>Valider mes inscriptions</button></form>
</c:otherwise>
</c:choose>
<%@ include file="pied.jspf" %>
