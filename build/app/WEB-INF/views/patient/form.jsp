<%@ page import="app.model.Patient, app.util.Html" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp" />
<%
    String ctx = request.getContextPath();
    Patient p = (Patient) request.getAttribute("patient");
    String sexe = p.getSexe() == null ? "" : p.getSexe();
    boolean nouveau = p.getId() == 0;
%>
<h1><%= nouveau ? "Nouveau patient" : "Modifier le patient n&deg;" + p.getId() %></h1>
<% if (request.getAttribute("erreur") != null) { %>
    <div class="err"><%= Html.e(request.getAttribute("erreur")) %></div>
<% } %>
<div class="card">
<%-- formulaire classique ; "patient.xxx" -> objet Patient --%>
<form method="post" action="<%= ctx %>/patient/enregistrer">
    <input type="hidden" name="patient.id" value="<%= p.getId() %>">
    <div class="row">
        <div><label>Nom *</label><input type="text" name="patient.nom" value="<%= Html.e(p.getNom()) %>"></div>
        <div><label>Prenom *</label><input type="text" name="patient.prenom" value="<%= Html.e(p.getPrenom()) %>"></div>
    </div>
    <div class="row">
        <div><label>Date de naissance</label><input type="date" name="patient.dateNaissance" value="<%= Html.e(p.getDateNaissance()) %>"></div>
        <div><label>Lieu de naissance</label><input type="text" name="patient.lieuNaissance" value="<%= Html.e(p.getLieuNaissance()) %>"></div>
    </div>
    <label>Sexe *</label>
    <select name="patient.sexe">
        <option value="">-- choisir --</option>
        <option value="M" <%= "M".equals(sexe) ? "selected" : "" %>>Masculin</option>
        <option value="F" <%= "F".equals(sexe) ? "selected" : "" %>>Feminin</option>
    </select>
    <label>Telephone</label>
    <input type="text" name="patient.telephone" value="<%= Html.e(p.getTelephone()) %>">
    <label>Adresse</label>
    <input type="text" name="patient.adresse" value="<%= Html.e(p.getAdresse()) %>">

    <% if (nouveau) { %>
    <h2>Compte de connexion du patient (optionnel)</h2>
    <p class="muted">Laisser vide si le patient n'a pas besoin de se connecter.</p>
    <div class="row">
        <div><label>Login</label><input type="text" name="login" value="<%= Html.e(request.getAttribute("login")) %>"></div>
        <div><label>Mot de passe (6 caracteres min.)</label><input type="password" name="motDePasse"></div>
    </div>
    <% } %>
    <p>
        <button class="btn" type="submit">Enregistrer</button>
        <a class="btn sec" href="<%= ctx %>/patient/liste">Annuler</a>
    </p>
</form>
</div>
<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
