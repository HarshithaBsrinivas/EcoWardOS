# Contributing to EcoWardOS

Thank you for your interest in contributing to **EcoWardOS**! We welcome contributions from developers of all skill levels. This project is built with high engineering standards, clean architecture, and open-source best practices.

---

## Code of Conduct

Please review and adhere to our [Code of Conduct](CODE_OF_CONDUCT.md) in all community interactions.

---

## Architectural Principles

1. **Modular Monolith Backend**: The core business logic, geospatial data persistence, and workflow orchestration reside in the Spring Boot backend (`backend/`).
2. **Dedicated ML Service**: Machine learning models and computer vision pipelines reside in the standalone FastAPI service (`ml-service/`).
3. **Clean Modern Frontend**: Built with React 18, TypeScript, Tailwind CSS, and Vite (`frontend/`).
4. **Software-Only & Hardware-Free**: EcoWardOS is strictly a software-only platform. Do not add IoT/hardware code.
5. **Responsible AI**: Assessments are clearly marked as AI-assisted decision aids, not certified human botanical authorities.

---

## Getting Started

### Prerequisites

- **Java Development Kit (JDK)** 21+
- **Apache Maven** 3.9+
- **Python** 3.10+ (with `venv` and `pip`)
- **Node.js** 18+ and **npm** 9+
- **Docker & Docker Compose** (optional for local full-stack run)

### Repository Setup

1. Fork and clone the repository:
   ```bash
   git clone https://github.com/your-username/EcoWardOS.git
   cd EcoWardOS
   ```
2. Copy environment template:
   ```bash
   cp .env.example .env
   ```

---

## Local Development Workflow

### 1. Database (PostgreSQL + PostGIS)
Start the PostGIS container:
```bash
docker compose up postgres -d
```

### 2. Backend (Spring Boot)
Navigate to `backend/` and run:
```bash
cd backend
mvn clean compile
mvn spring-boot:run
```
Verify health:
```bash
curl http://localhost:8080/api/health
# Response: {"status":"UP"}
```
Swagger UI is available at: `http://localhost:8080/swagger-ui/index.html`

### 3. ML Service (FastAPI)
Navigate to `ml-service/`:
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
Verify health:
```bash
curl http://localhost:8000/health
# Response: {"status":"UP"}
```

### 4. Frontend (React + Vite)
Navigate to `frontend/`:
```bash
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173` or `http://localhost:3000` in your browser.

---

## Branching & Commit Guidelines

### Branch Naming Convention
- `feat/feature-name` (e.g., `feat/jwt-auth-service`)
- `fix/bug-description` (e.g., `fix/spatial-index-query`)
- `docs/documentation-update` (e.g., `docs/api-spec-enhancement`)
- `refactor/component-cleanup` (e.g., `refactor/health-controller`)

### Conventional Commits
Please use clear, descriptive commit messages:
- `feat: add tree digital profile response dto`
- `fix: resolve coordinate bounding box parsing in postgis`
- `test: add unit tests for priority engine scoring`
- `docs: update architecture overview for modular monolith`

---

## Pull Request Checklist

Before submitting a Pull Request:
- [ ] Run backend tests: `cd backend && mvn test`
- [ ] Run ML service tests: `cd ml-service && pytest`
- [ ] Run frontend build: `cd frontend && npm run build`
- [ ] Ensure no secret keys, `.env` files, or binary artifacts are committed.
- [ ] Include clear description of changes, problem solved, and verification steps.
