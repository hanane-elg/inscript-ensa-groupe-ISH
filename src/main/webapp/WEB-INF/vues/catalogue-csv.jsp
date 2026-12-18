<%@ page contentType="text/csv;charset=UTF-8" session="false" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
code;intitule;filiere;semestre;places
<c:forEach var="m" items="${modules}">${m.code};${m.intitule};${m.filiere};${m.semestre};${m.places}
</c:forEach>
