<%@ page import="java.util.List, app.model.Patient, app.util.Html" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp" />
<%
    String ctx = request.getContextPath();
    List<Patient> patients = (List<Patient>) request.getAttribute("patients");
%>
<h1>Patients</h1>
<div class="toolbar">
    <form method="get" action="<%= ctx %>/patient/liste" class="inline">
        <input type="text" name="q" value="<%= Html.e(request.getAttribute("q")) %>" placeholder="Nom ou prenom" style="width:240px;display:inline-block">
        <button class="btn" type="submit">Rechercher</button>
    </form>
    <a class="btn" href="<%= ctx %>/patient/nouveau">+ Nouveau patient</a>
</div>
<table>
    <tr><th>N&deg;</th><th>Nom</th><th>Prenom</th><th>Naissance</th><th>Sexe</th><th>Telephone</th><th></th></tr>
    <% for (Patient p : patients) { %>
    <tr>
        <td><%= p.getId() %></td>
        <td><%= Html.e(p.getNom()) %></td>
        <td><%= Html.e(p.getPrenom()) %></td>
        <td><%= Html.e(p.getDateNaissance()) %></td>
        <td><%= Html.e(p.getSexe()) %></td>
        <td><%= Html.e(p.getTelephone()) %></td>
        <td>
            <a class="btn small" href="<%= ctx %>/patient/fiche?id=<%= p.getId() %>">Fiche + QR</a>
            <a class="btn small sec" href="<%= ctx %>/patient/modifier?id=<%= p.getId() %>">Modifier</a>
            <form class="inline" method="post" action="<%= ctx %>/patient/supprimer" onsubmit="return confirm('Supprimer ce patient ?')">
                <input type="hidden" name="id" value="<%= p.getId() %>">
                <button class="btn small danger" type="submit">Supprimer</button>
            </form>
        </td>
    </tr>
    <% } %>
    <% if (patients.isEmpty()) { %><tr><td colspan="7" class="muted">Aucun patient.</td></tr><% } %>
</table>
<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
