## ALPR Cloud (Java Spring Boot)

Features:
- Camera snapshot ingestion and ALPR via Plate Recognizer API
- Stores plate events with timestamp in PostgreSQL
- Arrival/Departure toggling and deduplication
- REST API and simple Thymeleaf UI for viewing, adding, deleting records
- Dockerized for cloud deployment

Run locally (Docker):
```bash
mvn -q -e -DskipTests package
docker compose up --build
```

Config (env vars):
- POSTGRES_HOST/PORT/DB/USER/PASSWORD
- PLATERECOGNIZER_API_KEY (optional)
- CAM1_SNAPSHOT_URL (optional; set to camera snapshot endpoint)

API examples:
```bash
curl http://localhost:8080/api/events
curl -X POST "http://localhost:8080/api/events?plate=1AB2345"
curl -X DELETE http://localhost:8080/api/events/1
```

Recommended outdoor camera:
- Axis Q1700-LE License Plate Camera or Dahua/IDIS LPR series with HTTP snapshot endpoint. Rugged outdoor IP66/IK10, 24/7 IR, -40°C, PoE, HTTPS, and onvif/RTSP support. Ensure a snapshot JPEG endpoint or webhook is available.

# Numberplates