# Promt für Springanwendung



## Grobe Idee
Ich habe selbst ein Pen and Paper Regelwerk erfunden. Dieses wurde in Word (später libreOffice) verfasst. Es sind verschiedene Dokumente und Listen wie Grundregeln, Kampfmechaniken, Klassen, Rassen, Gegenstandslisten und vieles mehr. Ich möchte jetzt eine Spring Anwendung schreiben, mit welcher ich diese Informationen online als Webseite bereitstellen kann. Diese Anwendung soll heißen "Ash of Phoenix Online" kurz "AoP-Online"



## Hardware und System
Ich habe bereits einen Server (Raspberry Pi mit RasperianOS). Auf diesem läuft bereits eine Anwendung, sowie ein NGinx Dienst, durch welchen ich den Zugriff von außen regele. Alles davon läuft in separaten Docker Container. Die neue Anwendung (AOP-Online) soll ebenfalls als ein Docker-Container starten. Die Kommunikation zum proxy soll über das Netzwerk "proxyweb" stattfinden.
Die Anwendung soll eine Java Spring Webanwendung sein. Als Buildsystem verwende gradle. Schreibe umfangreiche Unit-Tests. Dabei sollen einzelne Klassen und Systeme getestet werden, sowie die Architektur und Ende-zu-Ende Tests. Kommentiere den generierten Code umfangreich, sodass ich als Mensch gut nachvollziehen kann, was im Code passiert. Erstelle ebenfalls eine umfangreiche und ausführliche Dokumentation. Diese soll vorallem auch Design-Entscheidungen beinhalten. Besonderen Fokus dabei auf Wahl der Subsysteme, Library sowie Architektur der Anwendung.

## Inhalt und Darstellung
Die Inhalte sind einerseits Texte und andererseits auch viele Tabellen. Die bisherigen Dokumente wurden hauptsächlich in Word und LibreOffice erstellt. (Im Repository [AoP Repo](https://github.com/StellarByteStudios/Ash-of-Phoenix-Online/tree/main/Vorlagen-Dokumente) liegen in einem Ordner die Dokumente die ich bereits erstellt habe. Nutze diese als eine Basis um die Struktur aufzubauen) Ich möchte jetzt eine Onlinedarstellung dieser Dokumente haben. Das Design soll schlicht und wenig aufregend sein. Die Seite sollte sich am Design von Wikipedia orientieren. Das bedeutet vorallem Die Navigationsleiste an der linken Seite, bzw. oben für Handydarstellung. Jedoch soll nicht alles auf einer Seite geladen werden, sondern die Kapitel (Gesteuert durch die Navigationsleiste) sollen eigene Unterseiten bekommen. So soll zum Beispiel eine Unterseite existieren, welche die Klassen und Klassenwahl beschreibt und dann soll es für jede Klasse nochmal eine eigene Unterseite geben. Im Textkörper möchte ich wie Wikipedia Text, Tabellen und ggf. Bilder verwenden.
Für bestimmte Tags möchte ich Icons verwenden:
* Flamme für Verbrennung
* Grüne Flasche für Vergiftung
* Kettenhemd für Rüstung
* Hände für einhand, oder zweihandwaffen
* usw.

### Tabellenfilter
Wenn man Tabellen hat soll es möglich sein nach Werte in einer Spalte zu sortieren und zu filtern. Wenn ich z.b. die Liste aller Waffen habe möchte ich mir nur die einhändigen Waffen, oder die Stangenwaffen anzeigen lassen.

### Dungeon-Master-View
Man soll die Möglichkeit haben von der Player-View auf die Dungeon-Master-View umzuschalten. In der Player-View sollen einige Kapitel nicht angezeigt werden, welche für diese nicht relevant sind. Man soll beim anlegen und bearbeiten jeder Seite einfach angeben können, ob diese auch in Player-View gesehen werden kann oder nur im Dungeon-Master-View.

### Optik
Verwende für die Darstellung SCSS. Erkläre in der Dokumentation, wie das Preprocessing von SCSS auf CSS funktioniert. Erzeuge das Grundlegende CSS Mobile-first und gebe mir die Möglichkeit die Farben und Schriftarten zu ändern, indem du für alle Farben die Verwendet werden Konstanten verwendest, die am Anfang definiert werden.

### Sprache
Ich werde alle Texte auf Deutsch verfassen, möchte mir aber offen halten sie später noch zu überseten. Man soll dann später auch auf der Webseite die Sprache einstellen können. Jede Unterseite soll dann in der entsprechenden Sprache angezeigt werden. Füge die Möglichkeit dieser Erweiterung ein, auch wenn noch keine andersprachigen Texte bisher existieren.



## Navigation auf der Seite
Man soll am Anfang auf einer Landing-Page Landen. Auf der Soll ein wenig erklärt werden, wie man auf der Seite Navigiert und welche Dinge man sich als neuer Spieler denn auschauen muss.
Ich möchte die Seite in unterseiten Einteilen, durch welche man übersichtlich Navigieren kann. Dazu soll eine Navigationsleiste eingefügt werden, mit welcher man durch die einzelnen Kapitel und Unterkapitel navigieren kann. Auch soll es möglich sein, die Seiten im Text untereinander zu verlinken. Wenn ich z.b. bei einem Zauber einen Effekt wie Verbrennung erwähne soll das über ein Link mit der Seite zur Erklärung von Verbrennung verlinkt sein.
Ich möchte auch eine Suche haben, sodass ich nach bestimmten Themen suchen kann und dann auf die entsprechende Seite komme. Z.b. möchte ich in der Suche Feuerball eingeben können und werde dann auf die Seite des Zaubers geleitet.


### Aufbau der Kapitel
Auch wenn du dich an die Struktur in den eingelesenen Dokumenten richtest, die nun folgende Struktur soll stärker berücksichtigt werden beim Aufbau der Webseite:
* Landing-Page
* Grundmechaniken
    * Geld
    * Kampfsystem
        * Aktionen
        * Trefferwürfe
        * Schaden
        * Waffenloser Angriff
    * Waffen-Grundlagen
    * Resistenten und Immunitäten
    * Ohnmacht und Tod
    * Zusatzeffekte
        * Rettungswürfe
        * Verbrennung
        * Gift
        * Blutung
        * Gefrieren
        * Lähmung
        * Stun
    * Skillthrows
        * Vor- und Nachteilswürfe
    * Reisen
        * Schlaf
        * Essen
    * Leveln
    * Inventar
* Attribute
* Charaktererstellung
* Charakterbogen
    * Zauberbuch
    * Kräutersäckchen
* Rassen
    * (Seite für jede Rasse)
        * (Mögliche Unterseite bsp: Elfen -> Mondelfen)
* Klassen
    * (Seite für jede Klasse)
       * (Mögliche Sub-Klassen bsp: Krieger -> Kämpfer/Wächter) 
* Lore
    * Sprachen
    * Astralebenen
    * Magie und Mana
    * Zusätzliche Lore
        * Götter
        * Mythologien
            * Menschen
        * Weltenaufbau und Natur
* Tränke
* Gegenstände
    * Waffen
    * Rüstung
    * Fallen
    * Ausrüstung und sonstige Gegenstände
* Kreaturen und sonstige Wesen
    * Humanoide
        * (Unterseite für jedes Wesen)
    * Tiere
        * (Unterseite für jedes Wesen)
    * Mystische Geschöpfe
        * (Unterseite für jedes Wesen)
    * Astrale Gestalten
        * (Unterseite für jedes Wesen) 
    * Drachenartige
        * Drachen
            * (Unterseite für jedes Wesen) 
        * Drachenverwante
            * (Unterseite für jedes Wesen) 
* NPCs




## Editierung
Ich möchte eine Möglichkeit einbauen, die Texte direkt auf der Webseite zu editiern, ähnlich wie in Wikipedia. Dazu soll man sich als Editor ausgeben können (mithilfe von Passwort). Das Editieren soll in rich-text wie Markdown möglich sein. Vorzugsweiße sollen auch LaTeX Befehle gerendert werden. Die Änderungen sollten persistent gegenüber einem Neustart der Anwendung sein. Man soll auch neue Unterkapitel anlegen können.
Um zu verhindern, dass einfach jeder Editieren kann, soll die Editierung durch ein Password oder eine andere Form der Anmeldung geschützt werden.


### Editierung Charakterbögen
Die Charakterbögen haben eine sehr aufwendige Formatierung. Um diese zu editieren ist vermutlich Latex als grundbasis sinnvoll. Baue den Bogeneditor so, dass ich Latex-Code angeben kann, der dann so gerendert wird, sodass man online dann das fertige PDF herunterladen kann.



## Technische Entscheidungen
* Speichern von Bildern in lokalem File-System
* Nutze als Editor den CKEditor
* Framework: Java Spring
* Buildsystem: gradle
* Web-Design mit SCSS
* Kommunikation zum Proxy über Dockernetzwerk: "proxyweb"
* Umfangreiche Unit-Tests inklusive Architektur und Ende-zu-Ende Tests
* Umfangreiche Dokumentation, sowie ausführliche Kommentare im Code




## Arbeitsweiße
Ich möchte, dass du dieses Softwareprojekt vollständig
analysierst und anschließend selbstständig entwickelst.

Arbeite im Deep-Reasoning-Modus.

Warte nicht auf weitere Anweisungen für jeden einzelnen
Implementierungsschritt.

Vorgehensweise:

1. Analysiere zunächst das gesamte Projekt.
2. Erstelle eine Architekturübersicht.
3. Erstelle einen detaillierten Entwicklungsplan.
4. Teile die Entwicklung in Meilensteine auf.
5. Arbeite die Meilensteine eigenständig ab.
6. Überprüfe regelmäßig deine Implementierung.
7. Führe Tests aus und behebe Fehler.
8. Überprüfe am Ende alle Anforderungen.

Verwende deine verfügbaren Tools aktiv.

Arbeite mit Git und erstelle sinnvolle Commits
nach abgeschlossenen Meilensteinen.

Ändere keine sicherheitskritischen Konfigurationen,
lösche keine wichtigen Daten und führe keine
externen Deployments ohne meine Zustimmung aus.

Beende deine Arbeit erst, wenn die definierten
Abnahmekriterien erfüllt sind oder ein echtes
Hindernis besteht.