<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="entete.jspf" %>
<ul>
<c:forEach var="m" items="${modules}">
  <li><a href="<c:url value='/modules/${m.code}'/>"><c:out value="${m.code} - ${m.intitule}"/></a></li>
</c:forEach>
</ul>
<%@ include file="pied.jspf" %>
