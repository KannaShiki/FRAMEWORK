package app.controller;

import app.service.ExempleService;
import app.service.PatientService;
import app.util.Roles;
import app.util.Vues;
import app.util.ModelAndView;
import mg.itu.etu004361.Session;
import mg.itu.etu004361.annotation.Auth;
import mg.itu.etu004361.annotation.Controller;
import mg.itu.etu004361.annotation.Singleton;
import mg.itu.etu004361.annotation.UrlMapping;

@Controller
@Singleton
@Auth(roles = {})
public class DashboardController {

    private final ExempleService exemples = new ExempleService();
    private final PatientService patients = new PatientService();

    @UrlMapping(value = "/dashboard", method = "GET")
    public ModelAndView tableau(Session session) {

        // un patient n'a pas de tableau de bord : il va directement sur sa fiche
        Integer patientId = (Integer) session.getAttribute("patientId");

        if (Roles.PATIENT.equals(session.getRole()) && patientId != null) {
            return Vues.redirect("/patient/fiche?id=" + patientId);
        }

        ModelAndView mv = new ModelAndView("dashboard");
        mv.addObject("nbPatients", patients.compter());
        mv.addObject("nbExemples", exemples.compter());

        return mv;
    }
}
