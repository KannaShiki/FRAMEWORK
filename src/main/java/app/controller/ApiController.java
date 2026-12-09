package app.controller;

import java.util.List;

import app.model.Exemple;
import app.service.ExempleService;
import app.util.Roles;
import mg.itu.etu004361.annotation.Auth;
import mg.itu.etu004361.annotation.Controller;
import mg.itu.etu004361.annotation.Singleton;
import mg.itu.etu004361.annotation.UrlMapping;
import mg.itu.etu004361.annotation.WebAPI;

/** @WebAPI : la valeur retournee devient du JSON.
 *  Non connecte -> 401 (jamais de redirection pour une API). */
@Controller
@Singleton
@Auth(roles = {Roles.ADMIN})
public class ApiController {

    private final ExempleService exemples = new ExempleService();

    /** /api/exemples?q=abc */
    @WebAPI
    @UrlMapping(value = "/api/exemples", method = "GET")
    public List<Exemple> exemples(String q) {
        return exemples.rechercher(q);
    }
}
