<%@ page import="app.model.Patient, app.util.Html" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp" />
<%
    String ctx = request.getContextPath();
    Patient p = (Patient) request.getAttribute("patient");
    boolean connecte = session.getAttribute("utilisateur") != null;
%>
<div class="card" style="max-width:480px;margin:30px auto;">
    <h1>Patient n&deg;<%= p.getId() %></h1>
    <h2>Etat civil</h2>
    <p><b>Nom :</b> <%= Html.e(p.getNom()) %></p>
    <p><b>Prenom :</b> <%= Html.e(p.getPrenom()) %></p>
    <p><b>Date de naissance :</b> <%= Html.e(p.getDateNaissance()) %></p>
    <p><b>Lieu de naissance :</b> <%= Html.e(p.getLieuNaissance()) %></p>
    <p><b>Sexe :</b> <%= "M".equals(p.getSexe()) ? "Masculin" : "Feminin" %></p>
    <hr>
    <% if (!connecte) { %>
        <p class="muted">Le dossier complet est reserve au medecin et au patient.</p>
        <p><a class="btn" href="<%= ctx %>/login?retour=/patient/fiche%3Fid%3D<%= p.getId() %>">Se connecter pour voir le dossier complet</a></p>
    <% } else { %>
        <p class="muted">Votre compte n'a pas acces au dossier complet de ce patient.</p>
    <% } %>
</div>
<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
