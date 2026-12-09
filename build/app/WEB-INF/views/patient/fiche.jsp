<%@ page import="app.model.Patient, app.util.Html" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp" />
<%
    String ctx = request.getContextPath();
    Patient p = (Patient) request.getAttribute("patient");
    String qr = (String) request.getAttribute("qrCode");
    boolean medecin = "MEDECIN".equals(session.getAttribute("auth.role"));
%>
<h1>Fiche patient n&deg;<%= p.getId() %></h1>
<div class="row">
    <div class="card">
        <h2>Etat civil</h2>
        <p><b>Nom :</b> <%= Html.e(p.getNom()) %></p>
        <p><b>Prenom :</b> <%= Html.e(p.getPrenom()) %></p>
        <p><b>Date de naissance :</b> <%= Html.e(p.getDateNaissance()) %></p>
        <p><b>Lieu de naissance :</b> <%= Html.e(p.getLieuNaissance()) %></p>
        <p><b>Sexe :</b> <%= "M".equals(p.getSexe()) ? "Masculin" : "Feminin" %></p>
        <h2>Contact</h2>
        <p><b>Telephone :</b> <%= Html.e(p.getTelephone()) %></p>
        <p><b>Adresse :</b> <%= Html.e(p.getAdresse()) %></p>
        <% if (medecin) { %>
        <p>
            <a class="btn" href="<%= ctx %>/patient/modifier?id=<%= p.getId() %>">Modifier</a>
            <a class="btn sec" href="<%= ctx %>/patient/liste">Retour a la liste</a>
        </p>
        <% } %>
    </div>
    <div class="card" style="text-align:center">
        <h2>QR code</h2>
        <% if (qr != null) { %>
            <img src="<%= qr %>" alt="QR code du patient <%= p.getId() %>" width="220" height="220">
            <p class="muted">Scanner ce code ouvre la fiche publique dans l'application Java.</p>
        <% } else { %>
            <p class="muted">QR code pas encore genere.<br>Lancer le programme autonome : <code>./qrcode.sh</code></p>
        <% } %>
    </div>
</div>
<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
