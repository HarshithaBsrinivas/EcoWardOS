# API Specification

## 1. Overview

EcoWardOS REST APIs are documented with OpenAPI 3.0 standards.

---

## 2. Currently Implemented Endpoints (Phase 1)

### Backend Service (`http://localhost:8080`)

#### Health Check
```http
GET /api/health
```

**Response (200 OK):**
```json
{
  "status": "UP"
}
```

---

### ML Microservice (`http://localhost:8000`)

#### Health Check
```http
GET /health
```

**Response (200 OK):**
```json
{
  "status": "UP"
}
```

---

## 3. Planned Endpoints (Future Phases)

### Phase 2: Authentication
- `POST /api/auth/register` — Register a new citizen account
- `POST /api/auth/login` — Authenticate and receive JWT tokens
- `GET /api/auth/me` — Retrieve current user profile and roles

### Phase 3 & 4: Trees & AI Intelligence
- `GET /api/trees` — List trees with spatial/ward filtering
- `GET /api/trees/{id}` — Get complete digital tree profile & timeline
- `POST /api/trees/scan` — Upload image and trigger AI health assessment

### Phase 5 & 6: Geospatial & Priority Engine
- `GET /api/spatial/trees-in-bounds` — Fetch GeoJSON tree points within map viewport
- `GET /api/priority/queue` — Retrieve explainable high-priority triage cases

### Phase 7 & 8: Reports & Interventions
- `POST /api/reports` — Submit citizen observation report
- `POST /api/interventions/{caseId}/assign` — Assign intervention to field team
- `POST /api/interventions/{caseId}/verify` — Verify post-intervention recovery
