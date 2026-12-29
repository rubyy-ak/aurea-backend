<div align="center">

# Auréa

*Die Kunst, Düfte zu sammeln.*

[**Zur App →**](https://aurea-parfum.onrender.com)

</div>

---

Jeder Flakon erzählt eine Geschichte, doch je größer die Sammlung wird, desto schneller verliert man den Überblick.

**Auréa** ist eine Web-App für die eigene Parfümsammlung. Man legt seine Düfte mit ihren Noten an, bewertet sie, markiert Lieblinge und führt eine Wunschliste. Jeden Morgen schlägt Auréa einen Duft aus dem eigenen Regal vor, passend zum Wetter: leicht und frisch an warmen Tagen, warm und tief, wenn es draußen kalt ist.

## Backend

REST-API für Auréa, geschrieben mit Spring Boot. Das Frontend ist eine eigene Vue-Anwendung.

### Technik

- Java 25, Spring Boot 4.1.1, Gradle
- Spring Web MVC, Spring Data JPA, Spring Security, Bean Validation
- Datenbank: H2 (Datei) lokal und in den Tests, PostgreSQL in Produktion
- Wetterdaten: Open-Meteo (kostenlos, ohne API-Key)
- Logging mit SLF4J
- Tests mit JUnit 5, Mockito, AssertJ und MockMvc
- Deployment auf Render (Docker, `render.yaml`)

### Lokal starten

```bash
./gradlew bootRun
```

Das Backend läuft dann unter `http://localhost:8080`. Lokal wird eine H2-Datei unter `./data/aurea-dev` angelegt. Erlaubte Frontend-Adressen (CORS) sind standardmäßig `http://localhost:5173` und `http://localhost:5174`.

### Tests ausführen

```bash
./gradlew clean test
```

Die Tests laufen mit einer H2-In-Memory-Datenbank. GitHub Actions führt sie bei jedem Push aus, und Render deployt erst, wenn sie grün sind.

| Ordner | Inhalt |
|---|---|
| `controller` | HTTP-Tests mit MockMvc für alle Controller |
| `service` | Unit-Tests mit Mockito für `PerfumeService`, `AuthService`, `SuggestionService`, `ExampleService` |
| `entity` | Test für `Perfume` und `ScentFamily` |
| `weather` | Tests für `CurrentWeather` und `OpenMeteoWeatherClient` |

### Umgebungsvariablen (Produktion)

Die Zugangsdaten stehen nicht im Repository. Render setzt sie aus der Datenbank.

| Variable | Bedeutung |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Zugang zur PostgreSQL-Datenbank (`DB_PORT` ist standardmäßig 5432) |
| `CORS_ALLOWED_ORIGINS` | URL des Frontends |
| `PORT` | Port des Servers (Standard 8080) |

### API

Geschützte Endpunkte erwarten den Header `Authorization: Bearer <token>`. Den Token liefern Registrierung und Login, er ist 7 Tage gültig.

| Methode | Pfad | Beschreibung | Login nötig |
|---|---|---|---|
| POST | `/api/auth/register` | Nutzer registrieren | Nein |
| POST | `/api/auth/login` | Anmelden | Nein |
| POST | `/api/auth/logout` | Abmelden | Ja |
| GET | `/api/auth/me` | Aktueller Nutzer | Ja |
| GET | `/api/perfumes` | Liste, Filter: `status`, `family`, `q`, `favorite`, `sort` | Ja |
| GET | `/api/perfumes/{id}` | Ein Parfüm | Ja |
| POST | `/api/perfumes` | Parfüm anlegen | Ja |
| PUT | `/api/perfumes/{id}` | Parfüm ändern | Ja |
| DELETE | `/api/perfumes/{id}` | Parfüm löschen | Ja |
| POST | `/api/perfumes/{id}/purchase` | Von der Wunschliste in die Sammlung | Ja |
| GET | `/api/perfumes/suggestion` | Duftvorschlag zum Wetter (optional `temperature`, `weatherCode`) | Ja |
| GET | `/api/perfumes/summary` | Ausgabenübersicht | Ja |
| GET | `/api/weather` | Aktuelles Wetter | Nein |
| GET | `/api/examples` | Beispiel-Parfüms | Nein |
| GET | `/api/health` | Status für den Render-Healthcheck | Nein |
