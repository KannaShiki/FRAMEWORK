<%@ page import="app.util.Html" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp" />
<h1>Tableau de bord</h1>
<div class="stats">
    <div class="stat"><b><%= request.getAttribute("nbPatients") %></b>Patients</div>
    <% if ("ADMIN".equals(session.getAttribute("auth.role"))) { %>
    <div class="stat"><b><%= request.getAttribute("nbExemples") %></b>Exemples</div>
    <% } %>
</div>
<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
