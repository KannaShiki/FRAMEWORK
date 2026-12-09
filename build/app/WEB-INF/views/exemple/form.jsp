<%@ page import="app.model.Exemple, app.util.Html" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp" />
<%
    String ctx = request.getContextPath();
    Exemple x = (Exemple) request.getAttribute("exemple");
%>
<h1><%= x.getId() > 0 ? "Modifier" : "Nouveau" %></h1>
<% if (request.getAttribute("erreur") != null) { %>
    <div class="err"><%= Html.e(request.getAttribute("erreur")) %></div>
<% } %>
<div class="card">
<%-- multipart obligatoire pour l'upload ; "exemple.xxx" -> objet Exemple ; "fichier" -> MapFile --%>
<form method="post" action="<%= ctx %>/exemple/enregistrer" enctype="multipart/form-data">
    <input type="hidden" name="exemple.id" value="<%= x.getId() %>">
    <label>Nom *</label>
    <input type="text" name="exemple.nom" value="<%= Html.e(x.getNom()) %>">
    <label>Description</label>
    <textarea name="exemple.description"><%= Html.e(x.getDescription()) %></textarea>
    <div class="row">
        <div><label>Quantité</label><input type="text" name="exemple.quantite" value="<%= Html.e(x.getQuantite()) %>"></div>
        <div><label>Date</label><input type="date" name="exemple.dateAjout" value="<%= Html.e(x.getDateAjout()) %>"></div>
    </div>
    <label>Fichier (jpg, png, gif, pdf - 5 Mo max)</label>
    <input type="file" name="fichier">
    <p>
        <button class="btn" type="submit">Enregistrer</button>
        <a class="btn sec" href="<%= ctx %>/exemple/liste">Annuler</a>
    </p>
</form>
</div>
<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
