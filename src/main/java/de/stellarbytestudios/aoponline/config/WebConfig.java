package de.stellarbytestudios.aoponline.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Bindet das konfigurierte Upload-Verzeichnis (siehe {@code aop.uploads.directory}) als
 * statische Ressource unter {@code /uploads/**} ein.
 *
 * <p><b>Design-Entscheidung</b> (siehe docs/ARCHITECTURE.md, Abschnitt "Bild-Uploads"):
 * Bilder werden bewusst NICHT als Binärdaten in der Datenbank (BLOB) gespeichert, sondern im
 * lokalen Dateisystem des Raspberry Pi abgelegt (siehe Aufgabenstellung). Das hält die Datenbank
 * klein/schnell und erlaubt es, Bilder direkt über den vorhandenen nginx-Reverse-Proxy
 * auszuliefern, falls das später aus Performancegründen gewünscht ist.</p>
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${aop.uploads.directory}")
    private String uploadsDirectory;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadsDirectory + "/");
    }
}
