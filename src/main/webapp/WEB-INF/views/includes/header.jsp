<%@ page import="app.util.Html" %>
<%
    String ctx = request.getContextPath();
    String roleH = (String) session.getAttribute("auth.role");
    boolean connecte = session.getAttribute("utilisateur") != null;
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Mon application</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
<header class="top">
    <span class="logo">Mon application</span>
    <% if (connecte) { %>
        <% if ("MEDECIN".equals(roleH)) { %>
            <a href="<%= ctx %>/dashboard">Tableau de bord</a>
            <a href="<%= ctx %>/patient/liste">Patients</a>
        <% } else if ("PATIENT".equals(roleH)) { %>
            <a href="<%= ctx %>/dashboard">Mon dossier</a>
        <% } else { %>
            <a href="<%= ctx %>/dashboard">Tableau de bord</a>
        <% } %>
        <% if ("ADMIN".equals(roleH)) { %>
            <a href="<%= ctx %>/exemple/liste">Exemples</a>
            <a href="<%= ctx %>/outils/session">Outils</a>
        <% } %>
        <span class="user">
            <%= Html.e(session.getAttribute("nom")) %> (<%= Html.e(roleH) %>)
            &nbsp;<a href="<%= ctx %>/logout">Déconnexion</a>
        </span>
    <% } else { %>
        <span class="user"><a href="<%= ctx %>/login">Connexion</a></span>
    <% } %>
</header>
<main>
<%
    Object flash = session.getAttribute("flash");
    if (flash != null) {
        session.removeAttribute("flash");
%>
    <div class="msg"><%= Html.e(flash) %></div>
<% } %>
