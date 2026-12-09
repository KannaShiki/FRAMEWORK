<?php
// Configuration du site PHP (la page ouverte par le QR code).
// 'backend' : adresse du backend Java (mini framework) VU DEPUIS CE SERVEUR PHP.
//   Meme machine que Tomcat, deploy.sh par defaut -> http://localhost:8080/app
//   (ce n'est pas l'adresse que le telephone utilise : le telephone ne parle qu'a Apache)
return [
    'backend' => rtrim(getenv('BACKEND_URL') ?: 'http://localhost:8080/app', '/'),
];
