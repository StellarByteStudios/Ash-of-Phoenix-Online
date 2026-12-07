# Deployment auf dem Raspberry Pi

## Voraussetzungen

- Raspberry Pi OS (64-Bit empfohlen, damit offizielle ARM64-Images für Temurin/Postgres/Gradle
  genutzt werden können).
- Docker + Docker Compose v2 bereits installiert (laut Aufgabenstellung vorhanden).
- Das Docker-Netzwerk `proxyweb` existiert bereits (laut Aufgabenstellung) und wird vom
  vorhandenen nginx-Container verwendet.

## 1. Repository auf den Pi bringen

```bash
git clone <dieses-repository> aop-online
cd aop-online
gradle wrapper --gradle-version 8.10   # einmalig, falls gradlew/gradle-wrapper.jar fehlen
```

## 2. Umgebungsvariablen setzen

Eine lokale, **nicht** ins Git-Repository eingecheckte `.env`-Datei anlegen (siehe `.gitignore`):

```env
AOP_DB_PASSWORD=ein-langes-zufaelliges-passwort
AOP_ADMIN_USERNAME=admin
AOP_ADMIN_PASSWORD=ein-weiteres-starkes-passwort
# BCrypt-Hash der gemeinsamen Spielleiter-Kennung erzeugen, z.B.:
#   htpasswd -bnBC 10 "" 'meine-dm-kennung' | cut -d: -f2
AOP_DM_PASSPHRASE_HASH=$2y$10$...
```

## 3. Bauen und starten

```bash
docker compose -f docker-compose.example.yml --env-file .env up --build -d
```

Die Anwendung ist danach **innerhalb** des `proxyweb`-Netzwerks unter `http://aop-online:8080`
für den nginx-Container erreichbar (Container-Name = Service-Name in Docker-Netzwerken).

## 4. Beispiel-nginx-Konfiguration

Im bereits vorhandenen nginx-Container/-Compose-Projekt eine neue `server`- bzw.
`location`-Direktive ergänzen (Pfad/Dateiname hängt von der bestehenden nginx-Konfiguration ab):

```nginx
server {
    listen 443 ssl;
    server_name regelwerk.meine-domain.de;

    # ... bestehende SSL-Zertifikats-Konfiguration ...

    location / {
        proxy_pass http://aop-online:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

Wichtig: Der nginx-Container muss (wie bereits laut Aufgabenstellung der Fall) ebenfalls im
Netzwerk `proxyweb` hängen, damit er den Service-Namen `aop-online` auflösen kann.

## 5. Datensicherung

- **Datenbank:** `docker exec aop-online-db pg_dump -U aop_online aop_online > backup.sql`
  (regelmäßig per Cronjob, z.B. täglich).
- **Hochgeladene Bilder:** Docker-Volume `aop-online-uploads` (siehe `docker-compose.example.yml`)
  regelmäßig sichern (z.B. `docker run --rm -v aop-online-uploads:/data -v $(pwd):/backup
  alpine tar czf /backup/uploads-backup.tar.gz /data`).

## 6. Bekannte Einschränkungen dieser Anleitung

Diese Anleitung wurde **nicht auf echter Raspberry-Pi-Hardware getestet** (siehe
`docs/BEKANNTE_EINSCHRAENKUNGEN.md`) - insbesondere Build-Zeiten (Gradle-Build auf einem Pi kann
je nach Modell mehrere Minuten dauern) und die tatsächliche Performance der LaTeX-Kompilierung
unter Last wurden nicht gemessen.
