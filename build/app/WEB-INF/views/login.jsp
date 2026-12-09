<%@ page import="app.util.Html" %>
<jsp:include page="/WEB-INF/views/includes/header.jsp" />
<div class="card" style="max-width:380px;margin:40px auto;">
    <h1>Connexion</h1>
    <% if (request.getAttribute("erreur") != null) { %>
        <div class="err"><%= Html.e(request.getAttribute("erreur")) %></div>
    <% } %>
    <form method="post" action="<%= request.getContextPath() %>/login">
        <% if (request.getAttribute("retour") != null) { %>
            <input type="hidden" name="retour" value="<%= Html.e(request.getAttribute("retour")) %>">
        <% } %>
        <label>Login</label>
        <input type="text" name="login" value="<%= Html.e(request.getAttribute("login")) %>" autofocus>
        <label>Mot de passe</label>
        <input type="password" name="motDePasse">
        <p><button class="btn" type="submit">Se connecter</button></p>
    </form>
</div>
<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
