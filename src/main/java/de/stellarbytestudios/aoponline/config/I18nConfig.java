package de.stellarbytestudios.aoponline.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

import java.util.Locale;

/**
 * Grundgerüst für Mehrsprachigkeit (siehe Aufgabenstellung, Abschnitt "Sprache").
 *
 * <p>Auch wenn aktuell ausschließlich deutsche Inhalte existieren, ist die Infrastruktur dafür
 * bereits vollständig vorhanden:</p>
 * <ul>
 *   <li>Jede Seite kann über {@code ?lang=en} die Sprache wechseln (siehe {@link LocaleChangeInterceptor}),
 *       die Wahl wird für die restliche Sitzung in der Session gemerkt ({@link SessionLocaleResolver}).</li>
 *   <li>UI-Texte (Buttons, Labels) liegen in {@code messages_de.properties} /
 *       {@code messages_en.properties} - Spring löst automatisch die richtige Datei anhand des
 *       aktuellen {@link Locale} auf.</li>
 *   <li>Inhaltstexte liegen pro Sprache in {@code PageContent} (siehe dort), mit automatischem
 *       Rückfall auf Deutsch, solange eine Übersetzung fehlt.</li>
 * </ul>
 * Um eine neue Sprache zu ergänzen, genügt es später, (a) eine neue messages_xx.properties-Datei
 * anzulegen und (b) für die gewünschten Kapitel neue {@code PageContent}-Zeilen mit der
 * entsprechenden locale zu pflegen - am Datenmodell oder an dieser Konfiguration muss nichts
 * geändert werden.
 */
@Configuration
public class I18nConfig implements WebMvcConfigurer {

    @Bean
    public LocaleResolver localeResolver() {
        SessionLocaleResolver resolver = new SessionLocaleResolver();
        resolver.setDefaultLocale(Locale.GERMAN);
        return resolver;
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        return interceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
    }
}
