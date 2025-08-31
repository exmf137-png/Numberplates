LPR (Evidence SPZ) – Spring Boot
================================

Java/Spring Boot aplikace pro evidenci SPZ s časy příjezdu/odjezdu, web UI a REST API. Připraveno pro cloud nasazení.

Rychlý start (H2 dev profil)
----------------------------

```
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Aplikace poběží na http://localhost:8080

Lokálně s PostgreSQL (Docker Compose)
------------------------------------

```
docker compose up --build
```

- Web: http://localhost:8080
- DB:  localhost:5432 (db=lpr, user=postgres, pass=postgres)

Proměnné prostředí (cloud)
-------------------------

- DATABASE_URL – např. jdbc:postgresql://host:5432/lpr
- DATABASE_USERNAME
- DATABASE_PASSWORD
- PORT (volitelné, default 8080)

REST API
--------

- POST /api/events – ruční záznam
  - query/body: plate, type (ARRIVAL|DEPARTURE), time (ISO8601, volit.), source (volit.)
- POST /api/events/auto – LPR integrace; aplikace sama určí příjezd/odjezd dle otevřené session
  - query/body: plate, time (ISO8601, volit.), source (volit., např. camera-id)
- DELETE /api/events/{id} – smazání záznamu, sessione se přepočítají
- GET /api/events – seznam záznamů
- GET /api/sessions/open – otevřené pobyty (bez odjezdu)

Integrace LPR kamery / engine
-----------------------------

- Varianta A (kamera s LPR na edge): nakonfigurujte HTTP webhook na POST /api/events/auto?plate=...&source=...
- Varianta B (RTSP kamera + LPR engine): použijte Plate Recognizer nebo OpenALPR (Rekor) a nastavte webhook do aplikace.

Build Docker image
------------------

```
docker build -t lpr-app .
```

Nasazení do cloudu (příklad)
----------------------------

- Kubernetes: nasaďte image + Deployment, Service, Ingress. Předat DB tajemství přes Secret a ConfigMap.
- Render/Fly/Heroku: nastavte DATABASE_* proměnné, publikujte image nebo Git repo. Aplikace poslouchá na PORT.
