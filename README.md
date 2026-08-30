# EcoWardOS

> **AI-Powered Urban Environmental Intelligence & Ward Management Platform**

[![License: MIT](https://img.shields.io/badge/License-MIT-emerald.svg)](LICENSE)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![FastAPI](https://img.shields.io/badge/FastAPI-0.115+-009688.svg)](https://fastapi.tiangolo.com)
[![React](https://img.shields.io/badge/React-18.3+-61DAFB.svg)](https://react.dev)
[![PostgreSQL & PostGIS](https://img.shields.io/badge/PostGIS-16--3.4-336791.svg)](https://postgis.net)

EcoWardOS is an open-source civic-tech platform engineered to monitor, evaluate, and prioritize urban tree health across municipal wards. By transforming citizen observations into explainable, geo-indexed municipal action items, EcoWardOS empowers city authorities and community stewards to protect urban canopy cover through structured environmental interventions.

---

## 🏛️ Problem & Solution

### The Urban Canopy Crisis
Rapid urbanization, disease outbreaks, extreme heat, and delayed maintenance pose severe threats to urban green cover. Municipal authorities often lack real-time spatial visibility into tree health deterioration, while citizen complaints frequently arrive too late or lack diagnostic context.

### The EcoWardOS Solution
EcoWardOS bridges the gap between civic participation and municipal operations:
1. **Citizen Observation**: Citizens capture and submit geo-tagged images of distressed trees.
2. **AI Tree Health Assessment**: Computer vision models perform preliminary health analysis (healthy, stressed, diseased, critical).
3. **Tree Digital Profile**: Each urban tree maintains an immutable identity, longitudinal health timeline, and intervention history.
4. **Explainable Priority Engine**: Transparent scoring algorithm ranks interventions by severity, deterioration trends, and community reports.
5. **Authority Action Queue**: Municipal teams manage verified cases through a closed-loop intervention and recovery verification cycle.

---

## 🏗️ System Architecture

EcoWardOS follows a **Modular Monolith Backend** pattern complemented by a **Dedicated ML Microservice** for Python-based AI workloads:

```
                          ┌───────────────────────────┐
                          │  React 18 Frontend (Vite) │
                          │  TypeScript + Tailwind    │
                          └─────────────┬─────────────┘
                                        │ HTTP / REST
                                        ▼
                          ┌───────────────────────────┐
                          │ Modular Spring Boot 3 API │
                          │         (Java 21)         │
                          └───────┬───────────┬───────┘
                                  │           │ HTTP / JSON
                                  │           ▼
                                  │   ┌───────────────────────────┐
                                  │   │ Standalone FastAPI Service│
                                  │   │      (Python 3.10+)       │
                                  │   └───────────────────────────┘
                                  ▼
                    ┌───────────────────────────┐
                    │    PostgreSQL + PostGIS   │
                    │   Spatial & Relational DB │
                    └───────────────────────────┘
```

### Component Roles
- **Frontend (`frontend/`)**: Responsive, accessible Single-Page Application (SPA) designed with a nature-inspired, data-driven civic interface.
- **Backend (`backend/`)**: Modular Spring Boot monolith housing core domain workflows, security, PostGIS spatial queries, and API gateways.
- **ML Service (`ml-service/`)**: Isolated FastAPI service dedicated to deep learning models, image preprocessing, and botanical inference pipelines.
- **Database**: PostgreSQL with PostGIS extension for spatial distance queries, ward polygon boundaries, and spatial clustering.

---

## 🗺️ Project Roadmap & Implementation Status

To adhere to open-source software engineering rigor, features are implemented across structured phases:

| Phase | Module | Status | Description |
| :--- | :--- | :---: | :--- |
| **Phase 1** | **Foundation & Dev Environment** | **CURRENT** | Project scaffolding, Docker Compose, PostGIS setup, Spring Boot & FastAPI health endpoints, open-source docs, landing page. |
| **Phase 2** | Authentication & RBAC | Planned | JWT authentication, secure password hashing, role-based access (CITIZEN, AUTHORITY, FIELD_WORKER). |
| **Phase 3** | Tree Digital Profile | Planned | Tree identity registry, species classification, longitudinal health timeline, scan history. |
| **Phase 4** | AI Tree Intelligence | Planned | Computer vision inference pipeline, symptom detection, confidence-calibrated health classifications. |
| **Phase 5** | Geospatial Health Map | Planned | PostGIS spatial queries, Leaflet interactive mapping, ward boundary filtering, marker clustering. |
| **Phase 6** | Explainable Priority Engine | Planned | Algorithmic scoring (0-100) factoring severity, deterioration rate, and verified reports. |
| **Phase 7** | Citizen Reporting | Planned | Geo-referenced citizen incident submissions, duplicate detection, and abuse mitigation. |
| **Phase 8** | Authority Priority Queue | Planned | Municipal dashboard, triage workflows, and field inspection assignments. |
| **Phase 9** | Intervention & Recovery | Planned | Multi-stage intervention lifecycle and AI-assisted before/after recovery verification. |
| **Phase 10** | System Analytics | Planned | Ward-level canopy metrics, species distribution insights, and impact dashboards. |

---

## 🚀 Quick Start (Local Development)

### Prerequisites
- **Java 21+** & **Maven 3.9+**
- **Node.js 18+** & **npm 9+**
- **Python 3.10+**
- **Docker** & **Docker Compose** (for PostGIS container)

### Step 1: Environment Setup
```bash
cp .env.example .env
```

### Step 2: Launch PostGIS Database
```bash
docker compose up postgres -d
```

### Step 3: Start Spring Boot Backend
```bash
cd backend
mvn clean compile
mvn spring-boot:run
```
- API Base: `http://localhost:8080`
- Health Endpoint: `http://localhost:8080/api/health`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`

### Step 4: Start ML Service
```bash
cd ml-service
python -m venv .venv
# On Windows:
.venv\Scripts\activate
# On Linux/macOS:
source .venv/bin/activate

pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```
- Health Endpoint: `http://localhost:8000/health`
- Interactive OpenAPI Docs: `http://localhost:8000/docs`

### Step 5: Start React Frontend
```bash
cd frontend
npm install
npm run dev
```
- Web Application: `http://localhost:5173` (or `http://localhost:3000`)

---

## 🐳 Full-Stack Docker Deployment

To launch all four services (Postgres/PostGIS, Backend, ML Service, Frontend) together:

```bash
docker compose up --build
```

---

## 🔬 Responsible AI Statement

EcoWardOS incorporates artificial intelligence as an **assistive diagnostic tool** to augment human decision-making:
- **Decision Support, Not Certified Arborists**: AI outputs represent algorithmic confidence assessments to assist human arborists and municipal officers in triage.
- **Explainability**: Priority scores expose human-readable factor decompositions rather than opaque black-box ranks.
- **Uncertainty Transparency**: Low-confidence predictions flag mandatory human field verification.
- **Environmental Context**: Models account for limitations arising from lighting conditions, seasonal foliage variations, and camera sensor differences.

---

## 🧪 Testing

Run automated tests across all sub-projects:

```bash
# Backend unit tests
cd backend && mvn test

# ML service tests
cd ml-service && pytest

# Frontend build & type check
cd frontend && npm run build
```

---

## 📄 License & Community

- **License**: Released under the [MIT License](LICENSE).
- **Code of Conduct**: Please read our [Code of Conduct](CODE_OF_CONDUCT.md).
- **Contributing**: Follow the [Contributing Guide](CONTRIBUTING.md).
