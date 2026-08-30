# EcoWardOS — Product & Architecture Overview

> **AI-Powered Urban Environmental Intelligence & Municipal Ward Management Platform**  
> *Transforming citizen observations into explainable, geo-indexed municipal action items.*

---

## 1. Problem Statement
Rapid urbanization, extreme climate heatwaves, invasive pathogens, and delayed maintenance pose existential threats to municipal tree canopy cover. Urban forestry departments currently face three critical bottlenecks:
1. **Delayed Detection**: Distress is often identified only after catastrophic structural failure or irreversible canopy death.
2. **Unstructured Complaints**: Citizen reports submitted via generic municipal helplines lack standardized botanical evidence, spatial precision, and symptom classification.
3. **Black-Box Triage**: Resource-constrained municipal ward teams lack an auditable, deterministic method to prioritize high-risk trees over routine maintenance.

---

## 2. Target Users & Stakeholders

| User Persona | Role | Primary Goal in EcoWardOS |
| :--- | :--- | :--- |
| **Citizen Steward** | Neighborhood resident, student, environmental volunteer | Capture field photos, observe trees, track adopted trees, earn EcoScore badges. |
| **Ward Operations Lead** | Municipal officer, ward engineer, arborist manager | Triage incoming critical cases, inspect explainable priority factors, dispatch teams. |
| **Field Horticulture Team** | Certified arborist, pruning crew, soil specialist | Receive geo-routed work orders, apply botanical interventions, log before/after recovery data. |
| **City Leadership / Planner** | Municipal commissioner, sustainability director | Monitor ward-level canopy health trends, analyze SLA benchmarks, plan urban reforestation. |

---

## 3. User Journeys

```mermaid
flowchart TD
    A[Citizen notices distressed tree] --> B[Opens EcoWardOS Tree Scan]
    B --> C[Computer Vision extracts chlorosis & canker]
    C --> D[System calculates 0-100 Priority Score]
    D --> E[PostGIS indexes tree to Ward 17 boundary]
    E --> F[Municipal Operations Center queues case as CRITICAL]
    F --> G[Field Horticulture Team Alpha dispatched]
    G --> H[Intervention executed: Limb bracing & antifungal wash]
    H --> I[Follow-up scan at 90 days verifies 48% canopy regrowth]
    I --> J[Case verified & closed in public registry]
```

---

## 4. Core Product Loop
EcoWardOS operates on a closed-loop civic tech lifecycle:
$$\text{OBSERVE} \longrightarrow \text{UNDERSTAND} \longrightarrow \text{PRIORITIZE} \longrightarrow \text{INDEX} \longrightarrow \text{INTERVENE} \longrightarrow \text{VERIFY} \longrightarrow \text{RESTORE}$$

Unlike conventional civic apps that terminate when a ticket is marked "Resolved", EcoWardOS mandates **biological recovery verification** via subsequent field audit scans.

---

## 5. System Architecture
EcoWardOS uses a modular architecture engineered for public infrastructure reliability:

- **Frontend (`frontend/`)**: Single-Page Application built on React 18, TypeScript, Tailwind CSS, Leaflet spatial mapping, and Framer Motion micro-interactions.
- **Modular Monolith API (`backend/`)**: Spring Boot 3.3 (Java 21) handling authentication, role-based access control, domain workflows, and PostGIS spatial queries.
- **Botanical ML Microservice (`ml-service/`)**: Standalone FastAPI (Python 3.10+) service hosting PyTorch deep learning models for multi-spectral image inference.
- **Database (`postgres/`)**: PostgreSQL 16 with PostGIS 3.4 extensions for geospatial indexing (`ST_DWithin`, polygon containment).

---

## 6. AI Approach & Diagnostic Diagnostics
The botanical computer vision pipeline evaluates four primary symptom dimensions:
1. **Leaf Chlorosis & Discoloration**: Quantifies percentage loss of healthy chlorophyll reflectance.
2. **Canopy Density Deficit**: Measures crown dieback against standard species baselines.
3. **Moisture Deficit Stress**: Detects wilting, curling, and drought-induced branch sag.
4. **Structural & Trunk Lesions**: Flags bacterial canker, fungal fruiting bodies, and basal collar rot.

---

## 7. Explainable Decision Support & Priority Methodology
Rather than relying on opaque neural network outputs for municipal dispatch, EcoWardOS uses a **transparent, auditable 0–100 triage scoring formula**:

$$\text{Priority Score} = S_{\text{base}} + R_{\text{safety}} + D_{\text{reports}} + T_{\text{recency}} + E_{\text{eco}}$$

- **$S_{\text{base}}$ (Base Clinical Severity — max 45 pts)**: Critical/Diseased (+40), Stressed (+25), Healthy (+0).
- **$R_{\text{safety}}$ (Public Pathway Exposure — max 20 pts)**: Spatial intersection with primary sidewalk or transit line within 5 meters.
- **$D_{\text{reports}}$ (Citizen Incident Density — max 15 pts)**: Weighted count of verified independent community submissions.
- **$T_{\text{recency}}$ (Inspection Deficit — max 10 pts)**: Days elapsed beyond municipal ward inspection SLA.
- **$E_{\text{eco}}$ (Ecological & Heritage Value — max 10 pts)**: Mature specimen diameter and native biodiversity rating.

Every score in the interface features an interactive **"Why this priority?"** breakdown modal displaying individual point contributions.

---

## 8. Responsible AI & Data Ethics Statement
- **Augmentation, Not Replacement**: AI outputs serve as diagnostic triage assistance for human arborists and ward officers. Certified on-site inspection remains mandatory.
- **Uncertainty Calibration**: Inference runs with confidence below 75% trigger an explicit advisory banner requiring physical verification.
- **No Biased Scoring**: Priority models do not factor neighborhood socioeconomic status; scoring is strictly determined by botanical health and physical pedestrian safety.

---

## 9. Key Engineering Decisions
1. **Design System & Semantic Tokens**: Eliminated arbitrary styles in favor of nature-grounded CSS variables (`--color-forest-primary`, warm earth neutrals, semantic health indicators).
2. **Integrated Demo & Live Modes**: Seamless one-click switching allows reviewers to evaluate full workflows (Image Scanning, Leaflet Map, Municipal Queue, Recovery Sliders, EcoScore) without requiring live GPU cluster connectivity.
3. **Zero Heavy Framework Bloat**: Replaced complex mapping wrapper libraries with clean, native Leaflet integration for lightning-fast rendering.
4. **Accessible Micro-Interactions**: Fluid state feedback with Framer Motion that strictly respects user `prefers-reduced-motion` preferences.
