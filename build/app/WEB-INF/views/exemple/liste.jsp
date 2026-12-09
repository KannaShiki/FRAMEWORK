<%@ page import="java.util.List, app.model.Exemple, app.util.Html" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp" />
<%
    String ctx = request.getContextPath();
    boolean admin = "ADMIN".equals(session.getAttribute("auth.role"));
    List<Exemple> exemples = (List<Exemple>) request.getAttribute("exemples");
%>
<h1>Exemples</h1>
<div class="toolbar">
    <form method="get" action="<%= ctx %>/exemple/liste" class="inline">
        <input type="text" name="q" value="<%= Html.e(request.getAttribute("q")) %>" placeholder="Rechercher" style="width:240px;display:inline-block">
        <button class="btn" type="submit">Rechercher</button>
    </form>
    <a class="btn" href="<%= ctx %>/exemple/nouveau">+ Nouveau</a>
</div>
<table>
    <tr><th>Nom</th><th>Description</th><th>Quantité</th><th>Date</th><th>Fichier</th><th></th></tr>
    <% for (Exemple e : exemples) { %>
    <tr>
        <td><%= Html.e(e.getNom()) %></td>
        <td><%= Html.e(e.getDescription()) %></td>
        <td><%= Html.e(e.getQuantite()) %></td>
        <td><%= Html.e(e.getDateAjout()) %></td>
        <td><% if (e.getFichier() != null) { %><a href="<%= ctx %>/uploads/<%= Html.e(e.getFichier()) %>" target="_blank">ouvrir</a><% } %></td>
        <td>
            <a class="btn small sec" href="<%= ctx %>/exemple/modifier?id=<%= e.getId() %>">Modifier</a>
            <% if (admin) { %>
            <form class="inline" method="post" action="<%= ctx %>/exemple/supprimer" onsubmit="return confirm('Supprimer ?')">
                <input type="hidden" name="id" value="<%= e.getId() %>">
                <button class="btn small danger" type="submit">Supprimer</button>
            </form>
            <% } %>
        </td>
    </tr>
    <% } %>
    <% if (exemples.isEmpty()) { %><tr><td colspan="6" class="muted">Aucun élément.</td></tr><% } %>
</table>
<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
