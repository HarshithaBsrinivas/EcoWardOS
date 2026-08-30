# System Architecture Specification

## 1. Overview

EcoWardOS is designed as a **Modular Monolith** backend combined with a dedicated **Python/FastAPI ML Microservice** and a modern **React SPA Frontend**.

This architecture guarantees:
- **Low Operational Overhead**: A single, clean Spring Boot backend handles transactional business logic, spatial persistence, and client APIs.
- **Runtime Specialization**: Python handles machine learning and tensor computation efficiently in its own runtime.
- **High Cohesion**: Domain logic remains unified inside the modular backend without unnecessary distributed RPC complexity.

---

## 2. High-Level Architecture Diagram

```
                     ┌──────────────────────────────────┐
                     │         React 18 SPA             │
                     │  (TypeScript, Tailwind, Leaflet) │
                     └────────────────┬─────────────────┘
                                      │ HTTPS / REST JSON
                                      ▼
                     ┌──────────────────────────────────┐
                     │   Modular Spring Boot Backend    │
                     │          (Java 21)               │
                     │  ┌────────────────────────────┐  │
                     │  │ Security & Auth Module     │  │
                     │  │ Tree Intelligence Module   │  │
                     │  │ Priority Engine Module     │  │
                     │  │ Intervention Workflow      │  │
                     │  │ PostGIS Spatial Adapters   │  │
                     │  └────────────────────────────┘  │
                     └──────────┬──────────────┬────────┘
                                │              │ HTTP / JSON
                                │              ▼
                                │    ┌───────────────────────────┐
                                │    │  FastAPI ML Microservice  │
                                │    │     (Python 3.10+)        │
                                │    │ ┌───────────────────────┐ │
                                │    │ │ Computer Vision Model │ │
                                │    │ │ Health Inference      │ │
                                │    │ └───────────────────────┘ │
                                │    └───────────────────────────┘
                                ▼
                 ┌──────────────────────────────┐
                 │     PostgreSQL + PostGIS     │
                 │   (Geospatial & Relational)  │
                 └──────────────────────────────┘
```

---

## 3. Communication Protocols

| Source | Destination | Protocol | Description |
| :--- | :--- | :--- | :--- |
| Frontend | Backend | REST over HTTP/JSON | Client requests, authentication, data queries, and scan uploads. |
| Backend | ML Service | REST over HTTP/JSON | Asynchronous / synchronous inference requests for tree image diagnostics. |
| Backend | PostgreSQL | JDBC / Hibernate Spatial | Spatial queries (PostGIS), relational transactions, and domain persistence. |

---

## 4. Phase 1 Implementation Scope

In **Phase 1**, all services expose standardized health check endpoints to verify connectivity and runtime readiness:
- `GET /api/health` on Spring Boot Backend -> `{"status": "UP"}`
- `GET /health` on FastAPI ML Service -> `{"status": "UP"}`

Subsequent modules (Auth, Spatial, AI, Priority Engine) will be integrated modularly into these established service foundations.
