package de.stellarbytestudios.aoponline.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;

/**
 * Liefert ausschließlich die GET-Ansicht des Login-Formulars - das eigentliche Einloggen
 * (POST /login) wird vollständig von Spring Security's {@code formLogin()} übernommen
 * (siehe SecurityConfig), hier ist KEIN eigener POST-Handler nötig.
 */
@Controller
public class AuthViewController {

    @GetMapping("/login")
    public String loginForm(@RequestParam(required = false) String error, Model model) {
        model.addAttribute("loginFailed", error != null);
        return "pages/login";
    }
}
