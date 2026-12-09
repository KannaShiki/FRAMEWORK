<%@ page import="app.util.Html" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp" />
<%  String ctx = request.getContextPath(); %>
<h1>Outils de test (sprints 9 et 11)</h1>
<div class="card">
    <h3>Sprint 9 : session</h3>
    <p>Session : <code><%= Html.e(request.getAttribute("sessionId")) %></code><br>
       Utilisateur : <b><%= Html.e(request.getAttribute("utilisateur")) %></b>
       (<%= Html.e(request.getAttribute("role")) %>)<br>
       Visites de cette page dans cette session : <b><%= request.getAttribute("visites") %></b></p>
    <p class="muted">Ouvrez cette page dans 2 navigateurs (ou une fenêtre privée), connectés avec
       des comptes différents : chacun a son identifiant de session et son compteur.</p>
    <h3>Sprint 11 : singleton</h3>
    <p>Rechargez plusieurs fois ces deux liens :</p>
    <ul>
        <li><a href="<%= ctx %>/outils/compteur-singleton" target="_blank">Contrôleur @Singleton</a> (le compteur monte, partagé entre tous)</li>
        <li><a href="<%= ctx %>/outils/compteur-requete" target="_blank">Contrôleur normal</a> (toujours 1)</li>
    </ul>
    <h3>API JSON : @WebAPI</h3>
    <ul>
        <li><a href="<%= ctx %>/api/exemples?q=" target="_blank">/api/exemples</a></li>
    </ul>
</div>
<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
