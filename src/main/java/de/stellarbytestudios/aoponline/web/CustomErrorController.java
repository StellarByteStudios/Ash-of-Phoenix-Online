package de.stellarbytestudios.aoponline.web;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Ergänzt {@link GlobalExceptionHandler} um den einen Fall, den ein {@code @ExceptionHandler}
 * NICHT abdecken kann: Fehler, die nie bei einem unserer eigenen Controller ankommen - allen
 * voran eine komplett unbekannte URL (z.B. ein alter/kaputter Link) oder ein vom statischen
 * Ressourcen-Handler nicht gefundenes Bild.
 *
 * <p>Spring Boot leitet JEDEN unbehandelten HTTP-Fehlerstatus (unabhängig von seiner Quelle)
 * automatisch an den konfigurierten Fehlerpfad {@code /error} weiter (Standard-Mechanismus des
 * Servlet-Containers in Verbindung mit Spring Boots {@code ErrorPageRegistrar}). Indem dieser
 * Controller GENAU DIESEN Pfad selbst übernimmt, wird Spring Boots generische
 * "Whitelabel Error Page" durch unsere eigenen, gestalteten Vorlagen ersetzt.</p>
 */
@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object statusAttribute = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int statusCode = (statusAttribute instanceof Integer code) ? code : 500;

        if (statusCode == 404) {
            model.addAttribute("requestedPath", request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI));
            return "pages/not-found";
        }

        model.addAttribute("message", "Es ist ein unerwarteter Fehler aufgetreten (HTTP " + statusCode + ").");
        return "pages/error";
    }
}
