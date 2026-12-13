-- ============================================================
-- EmergencySync Database Schema
-- V1 - Initial Schema
-- ============================================================

-- Enable PostGIS extension for geospatial support
CREATE EXTENSION IF NOT EXISTS postgis;

-- ============================================================
-- USERS
-- ============================================================
CREATE TABLE users (
                       id          UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
                       email       VARCHAR(255) NOT NULL UNIQUE,
                       password    VARCHAR(255) NOT NULL,
                       full_name   VARCHAR(255) NOT NULL,
                       phone       VARCHAR(20),
                       role        VARCHAR(50)  NOT NULL,
                       is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
                       created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
                       updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- ============================================================
-- HOSPITALS
-- ============================================================
CREATE TABLE hospitals (
                           id                       UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
                           name                     VARCHAR(255) NOT NULL,
                           registration_no          VARCHAR(100) NOT NULL UNIQUE,
                           address                  TEXT         NOT NULL,
                           city                     VARCHAR(100) NOT NULL,
                           phone                    VARCHAR(20)  NOT NULL,
                           email                    VARCHAR(255),
                           location                 GEOMETRY(POINT, 4326) NOT NULL,
                           is_active                BOOLEAN      NOT NULL DEFAULT TRUE,
                           is_accepting_emergencies BOOLEAN      NOT NULL DEFAULT TRUE,
                           created_by               UUID         REFERENCES users(id),
                           created_at               TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
                           updated_at               TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_hospitals_location ON hospitals USING GIST(location);

-- ============================================================
-- HOSPITAL DEPARTMENTS
-- ============================================================
CREATE TABLE hospital_departments (
                                      id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
                                      hospital_id UUID         NOT NULL REFERENCES hospitals(id),
                                      name        VARCHAR(255) NOT NULL,
                                      is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
                                      created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
                                      updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

                                      CONSTRAINT uq_hospital_department UNIQUE (hospital_id, name)
);

-- ============================================================
-- HOSPITAL RESOURCES
-- ============================================================
CREATE TABLE hospital_resources (
                                    id              UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
                                    hospital_id     UUID         NOT NULL REFERENCES hospitals(id),
                                    resource_type   VARCHAR(100) NOT NULL,
                                    total_count     INT          NOT NULL DEFAULT 0,
                                    available_count INT          NOT NULL DEFAULT 0,
                                    last_updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
                                    updated_by      UUID         REFERENCES users(id),
                                    version         INT          NOT NULL DEFAULT 0,
                                    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
                                    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

                                    CONSTRAINT uq_hospital_resource UNIQUE (hospital_id, resource_type),
                                    CONSTRAINT chk_available_lte_total CHECK (available_count <= total_count),
                                    CONSTRAINT chk_counts_non_negative CHECK (total_count >= 0 AND available_count >= 0)
);

-- ============================================================
-- AMBULANCES
-- ============================================================
CREATE TABLE ambulances (
                            id                  UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
                            vehicle_no          VARCHAR(50) NOT NULL UNIQUE,
                            registration_no     VARCHAR(100) NOT NULL UNIQUE,
                            status              VARCHAR(50)  NOT NULL DEFAULT 'AVAILABLE',
                            current_location    GEOMETRY(POINT, 4326),
                            location_updated_at TIMESTAMPTZ,
                            assigned_user_id    UUID         REFERENCES users(id),
                            is_active           BOOLEAN      NOT NULL DEFAULT TRUE,
                            created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
                            updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_ambulances_location ON ambulances USING GIST(current_location);

-- ============================================================
-- EMERGENCY CASES
-- ============================================================
CREATE TABLE emergency_cases (
                                 id                    UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
                                 case_number           VARCHAR(50) NOT NULL UNIQUE,
                                 ambulance_id          UUID        NOT NULL REFERENCES ambulances(id),
                                 created_by            UUID        NOT NULL REFERENCES users(id),

    -- Patient information
                                 patient_name          VARCHAR(255),
                                 patient_age           INT,
                                 patient_gender        VARCHAR(20),
                                 reported_injuries     TEXT,
                                 reported_symptoms     TEXT,
                                 vital_signs           JSONB,
                                 additional_notes      TEXT,

    -- AI output
                                 ai_summary            TEXT,
                                 ai_structured_data    JSONB,
                                 ai_processed_at       TIMESTAMPTZ,

    -- Location
                                 incident_location     GEOMETRY(POINT, 4326) NOT NULL,
                                 incident_address      TEXT,

    -- State
                                 status                VARCHAR(50) NOT NULL DEFAULT 'CREATED',

    -- Confirmed destination
                                 confirmed_hospital_id UUID        REFERENCES hospitals(id),
                                 confirmed_at          TIMESTAMPTZ,

    -- Arrival
                                 arrived_at            TIMESTAMPTZ,
                                 handover_completed_at TIMESTAMPTZ,

                                 created_at            TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                 updated_at            TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_emergency_cases_location ON emergency_cases USING GIST(incident_location);
CREATE INDEX idx_emergency_cases_status   ON emergency_cases(status);
CREATE INDEX idx_emergency_cases_ambulance ON emergency_cases(ambulance_id);

-- ============================================================
-- EMERGENCY CASE EVENTS (state transition history)
-- ============================================================
CREATE TABLE emergency_case_events (
                                       id           UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
                                       case_id      UUID        NOT NULL REFERENCES emergency_cases(id),
                                       from_status  VARCHAR(50),
                                       to_status    VARCHAR(50) NOT NULL,
                                       triggered_by UUID        REFERENCES users(id),
                                       notes        TEXT,
                                       metadata     JSONB,
                                       occurred_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_case_events_case_id ON emergency_case_events(case_id);

-- ============================================================
-- HOSPITAL MATCH RESULTS
-- ============================================================
CREATE TABLE hospital_match_results (
                                        id               UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
                                        case_id          UUID         NOT NULL REFERENCES emergency_cases(id),
                                        hospital_id      UUID         NOT NULL REFERENCES hospitals(id),
                                        distance_meters  INT          NOT NULL,
                                        match_score      DECIMAL(5,2),
                                        match_reasons    JSONB,
                                        is_suitable      BOOLEAN      NOT NULL DEFAULT FALSE,
                                        created_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_match_results_case_id ON hospital_match_results(case_id);

-- ============================================================
-- EMERGENCY REQUESTS (coordination workflow)
-- ============================================================
CREATE TABLE emergency_requests (
                                    id               UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
                                    case_id          UUID        NOT NULL REFERENCES emergency_cases(id),
                                    hospital_id      UUID        NOT NULL REFERENCES hospitals(id),
                                    sent_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                    status           VARCHAR(50) NOT NULL DEFAULT 'PENDING',
                                    responded_at     TIMESTAMPTZ,
                                    responded_by     UUID        REFERENCES users(id),
                                    rejection_reason TEXT,
                                    notes            TEXT,

                                    CONSTRAINT uq_case_hospital_request UNIQUE (case_id, hospital_id)
);

CREATE INDEX idx_emergency_requests_case_id     ON emergency_requests(case_id);
CREATE INDEX idx_emergency_requests_hospital_id ON emergency_requests(hospital_id);
CREATE INDEX idx_emergency_requests_status      ON emergency_requests(status);

-- ============================================================
-- AMBULANCE LOCATION HISTORY (tracking)
-- ============================================================
CREATE TABLE ambulance_location_history (
                                            id           UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
                                            ambulance_id UUID        NOT NULL REFERENCES ambulances(id),
                                            case_id      UUID        REFERENCES emergency_cases(id),
                                            location     GEOMETRY(POINT, 4326) NOT NULL,
                                            recorded_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_location_history_ambulance ON ambulance_location_history(ambulance_id);
CREATE INDEX idx_location_history_location  ON ambulance_location_history USING GIST(location);

-- ============================================================
-- PATIENT HANDOVERS
-- ============================================================
CREATE TABLE patient_handovers (
                                   id                   UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
                                   case_id              UUID        NOT NULL UNIQUE REFERENCES emergency_cases(id),
                                   hospital_id          UUID        NOT NULL REFERENCES hospitals(id),
                                   handed_over_by       UUID        REFERENCES users(id),
                                   received_by          UUID        REFERENCES users(id),
                                   handover_notes       TEXT,
                                   handover_data        JSONB,
                                   completed_at         TIMESTAMPTZ,
                                   created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                   updated_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ============================================================
-- AUDIT LOGS
-- ============================================================
CREATE TABLE audit_logs (
                            id          UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
                            user_id     UUID        REFERENCES users(id),
                            action      VARCHAR(100) NOT NULL,
                            entity_type VARCHAR(100) NOT NULL,
                            entity_id   UUID,
                            old_data    JSONB,
                            new_data    JSONB,
                            ip_address  VARCHAR(45),
                            occurred_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_logs_user_id     ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_entity      ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_logs_occurred_at ON audit_logs(occurred_at);
