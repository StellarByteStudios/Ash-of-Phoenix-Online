package de.stellarbytestudios.aoponline.web;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Steuert den Wechsel zwischen Spieler- und Spielleiter-Ansicht (siehe Aufgabenstellung,
 * Abschnitt "Dungeon-Master-View"). Bewusst NICHT über Spring Security realisiert, da es sich
 * nicht um ein individuelles Benutzerkonto handelt, sondern um eine gemeinsam genutzte Kennung
 * für "diese Person sitzt gerade als Spielleitung am Tisch" (vergleichbar einem Veranstaltungs-Code).
 */
@Controller
@RequiredArgsConstructor
public class ViewModeController {

    private final PasswordEncoder passwordEncoder;

    @Value("${aop.dm-passphrase-hash}")
    private String dmPassphraseHash;

    @GetMapping("/ansicht/dm")
    public String showDmLoginForm() {
        return "pages/dm-login";
    }

    @PostMapping("/ansicht/dm")
    public String activateDmMode(@RequestParam String passphrase, HttpSession session, Model model) {
        if (passwordEncoder.matches(passphrase, dmPassphraseHash)) {
            session.setAttribute(ViewModeSupport.SESSION_ATTRIBUTE, Boolean.TRUE);
            return "redirect:/";
        }
        model.addAttribute("error", "Falsche Kennung.");
        return "pages/dm-login";
    }

    @PostMapping("/ansicht/spieler")
    public String deactivateDmMode(HttpSession session) {
        session.removeAttribute(ViewModeSupport.SESSION_ATTRIBUTE);
        return "redirect:/";
    }
}
