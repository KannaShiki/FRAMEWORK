package app.controller;

import java.util.concurrent.atomic.AtomicInteger;

import app.util.Roles;
import mg.itu.etu004361.annotation.Auth;
import mg.itu.etu004361.annotation.Controller;
import mg.itu.etu004361.annotation.Singleton;
import mg.itu.etu004361.annotation.UrlMapping;

/** Sprint 11 : UNE instance pour tous les utilisateurs -> le compteur
 *  augmente a chaque requete (AtomicInteger car acces simultanes). */
@Controller
@Singleton
@Auth(roles = {Roles.ADMIN})
public class CompteurSingletonController {

    private final AtomicInteger compteur = new AtomicInteger();

    @UrlMapping(value = "/outils/compteur-singleton", method = "GET")
    public String compteur() {
        return "Controleur @Singleton - compteur = " + compteur.incrementAndGet()
                + " (partage entre tous les navigateurs)";
    }
}
