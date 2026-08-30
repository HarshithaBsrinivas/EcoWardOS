# Relational & PostGIS Data Model Specification

## 1. Overview

This document outlines the planned entity relationships and spatial data models for EcoWardOS. 

> [!NOTE]
> In accordance with Phase 1 constraints, domain entities and schema migrations are defined conceptually here and will be created in their respective subsequent implementation phases (Phase 2 & Phase 3).

---

## 2. Core Entities & Spatial Schema

```mermaid
erDiagram
    WARD ||--o{ TREE : contains
    WARD ||--o{ USER : assigns
    USER ||--o{ CITIZEN_REPORT : submits
    USER ||--o{ INTERVENTION : performs
    TREE ||--o{ TREE_SCAN : has
    TREE_SCAN ||--|| TREE_HEALTH_ASSESSMENT : yields
    TREE ||--o{ CITIZEN_REPORT : references
    TREE ||--o{ INTERVENTION_CASE : initiates
    INTERVENTION_CASE ||--o{ INTERVENTION : comprises

    WARD {
        uuid id PK
        string ward_number
        string name
        geometry boundary "PostGIS Polygon (EPSG:4326)"
    }

    TREE {
        uuid id PK
        string tree_code UK "e.g. BLR-TREE-02481"
        string species
        geometry location "PostGIS Point (EPSG:4326)"
        string current_health
        string severity
        float ai_confidence
        int priority_score
        uuid ward_id FK
        timestamp created_at
        timestamp last_scanned_at
    }

    TREE_SCAN {
        uuid id PK
        uuid tree_id FK
        uuid user_id FK
        string image_url
        geometry scan_location "PostGIS Point (EPSG:4326)"
        timestamp scanned_at
    }

    TREE_HEALTH_ASSESSMENT {
        uuid id PK
        uuid scan_id FK
        string health_status "HEALTHY, STRESSED, DRY, DISEASED, CRITICAL"
        float confidence
        string severity "LOW, MEDIUM, HIGH, CRITICAL"
        jsonb visible_indicators
        string recommendation
        int follow_up_days
    }

    CITIZEN_REPORT {
        uuid id PK
        uuid tree_id FK
        uuid user_id FK
        string issue_type "DISEASE, WATER_STRESS, PHYSICAL_DAMAGE, FALLEN, OTHER"
        string description
        string image_url
        geometry location "PostGIS Point (EPSG:4326)"
        string status "SUBMITTED, UNDER_REVIEW, VERIFIED, ACTION_REQUIRED, RESOLVED"
        timestamp created_at
    }

    INTERVENTION_CASE {
        uuid id PK
        uuid tree_id FK
        string priority_level "LOW, MEDIUM, HIGH, CRITICAL"
        int calculated_priority
        jsonb priority_reasons
        string status "OPEN, ASSIGNED, IN_PROGRESS, INTERVENTION_COMPLETED, VERIFICATION_REQUIRED, VERIFIED, CLOSED"
        timestamp opened_at
        timestamp closed_at
    }

    INTERVENTION {
        uuid id PK
        uuid case_id FK
        uuid assigned_user_id FK
        string intervention_type "PRUNING, WATERING, PEST_TREATMENT, SOIL_AERATION"
        string notes
        timestamp performed_at
    }
```

---

## 3. PostGIS Geometry Fields

- **Tree Locations (`geometry(Point, 4326)`)**: Enables high-performance indexed queries (`ST_DWithin`, `ST_DistanceSphere`) for proximity search and spatial clustering.
- **Ward Boundaries (`geometry(Polygon, 4326)`)**: Enables spatial containment joins (`ST_Contains`) to automatically associate tree coordinates with municipal ward administrative polygons.
