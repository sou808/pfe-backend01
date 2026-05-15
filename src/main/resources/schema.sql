-- ============================================================
-- CarbonTracker - Schéma PostgreSQL
-- Base : carbontracker | User : pfe | Password : 0000
-- ============================================================

-- Créer la base si besoin (à exécuter en dehors de la base cible)
-- CREATE DATABASE carbontracker;

-- ── COMPANY ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS company (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL
);

-- ── USERS ────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id             BIGSERIAL PRIMARY KEY,
    name           VARCHAR(100),
    email_contact  VARCHAR(150) UNIQUE NOT NULL,
    password       VARCHAR(255) NOT NULL,
    role           VARCHAR(20)  NOT NULL DEFAULT 'USER',
    company_name   VARCHAR(150),
    company_id     BIGINT REFERENCES company(id),
    address        VARCHAR(255),
    phone          VARCHAR(30)
);

-- ── SECTORS ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS sectors (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    icon        VARCHAR(20),
    color       VARCHAR(20),
    unit_label  VARCHAR(50),
    created_at  TIMESTAMP DEFAULT NOW()
);

-- ── SCOPE_DEFINITIONS ────────────────────────────────────────
CREATE TABLE IF NOT EXISTS scope_definitions (
    id             BIGSERIAL PRIMARY KEY,
    sector_id      BIGINT NOT NULL REFERENCES sectors(id) ON DELETE CASCADE,
    scope_number   INT    NOT NULL DEFAULT 1,
    label          VARCHAR(20)  NOT NULL,
    title          VARCHAR(150) NOT NULL,
    description    TEXT,
    formula        TEXT NOT NULL,
    unit           VARCHAR(30) DEFAULT 'tCO₂e',
    variables_json TEXT
);

-- ── SCOPE_VARIABLES ──────────────────────────────────────────
CREATE TABLE IF NOT EXISTS scope_variables (
    id          BIGSERIAL PRIMARY KEY,
    scope_id    BIGINT NOT NULL REFERENCES scope_definitions(id) ON DELETE CASCADE,
    var_key     VARCHAR(80)  NOT NULL,
    description VARCHAR(255)
);

-- ── EQUIPMENT_PRESETS ────────────────────────────────────────
CREATE TABLE IF NOT EXISTS equipment_presets (
    id                  BIGSERIAL PRIMARY KEY,
    sector_id           BIGINT REFERENCES sectors(id) ON DELETE SET NULL,
    name                VARCHAR(150) NOT NULL,
    manufacturer        VARCHAR(100),
    family              VARCHAR(100),
    category            VARCHAR(100),
    preset_values_json  TEXT
);

-- ── EQUIPMENT_SPECS ──────────────────────────────────────────
CREATE TABLE IF NOT EXISTS equipment_specs (
    id           BIGSERIAL PRIMARY KEY,
    equipment_id BIGINT NOT NULL REFERENCES equipment_presets(id) ON DELETE CASCADE,
    label        VARCHAR(150),
    value        VARCHAR(255),
    icon         VARCHAR(50),
    sort_order   INT DEFAULT 0
);

-- ── CALCULATION_RESULTS ──────────────────────────────────────
CREATE TABLE IF NOT EXISTS calculation_results (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    sector_id           BIGINT REFERENCES sectors(id) ON DELETE SET NULL,
    equipment_name      VARCHAR(150),
    equipment_category  VARCHAR(100),
    quantity            INT     NOT NULL DEFAULT 1,
    scope1_value        DOUBLE PRECISION NOT NULL DEFAULT 0,
    scope2_value        DOUBLE PRECISION NOT NULL DEFAULT 0,
    scope3_value        DOUBLE PRECISION NOT NULL DEFAULT 0,
    total_value         DOUBLE PRECISION NOT NULL DEFAULT 0,
    inputs_json         TEXT,
    calculated_at       TIMESTAMP DEFAULT NOW()
);

-- ── CALCULATIONS (entité Calculation legacy) ─────────────────
CREATE TABLE IF NOT EXISTS calculations (
    id             BIGSERIAL PRIMARY KEY,
    user_id        BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    scope1         DOUBLE PRECISION,
    scope2         DOUBLE PRECISION,
    scope3         DOUBLE PRECISION,
    total          DOUBLE PRECISION,
    sector_name    VARCHAR(150),
    equipment_name VARCHAR(150),
    quantity       INT,
    created_at     TIMESTAMP DEFAULT NOW()
);

-- ── CALCULATION_INPUTS ───────────────────────────────────────
CREATE TABLE IF NOT EXISTS calculation_inputs (
    id             BIGSERIAL PRIMARY KEY,
    calculation_id BIGINT NOT NULL REFERENCES calculations(id) ON DELETE CASCADE,
    var_key        VARCHAR(80) NOT NULL,
    value          DOUBLE PRECISION NOT NULL
);

-- ── INDEX ────────────────────────────────────────────────────
CREATE INDEX IF NOT EXISTS idx_calculations_user_id ON calculation_results(user_id);
CREATE INDEX IF NOT EXISTS idx_calculations_sector_id ON calculation_results(sector_id);
CREATE INDEX IF NOT EXISTS idx_calc_inputs_calc_id ON calculation_inputs(calculation_id);

-- ── SAMPLE DATA : Secteur Aviation ───────────────────────────
INSERT INTO sectors (name, description, icon, color, unit_label) VALUES
('Aviation', 'Émissions du transport aérien (vols commerciaux et fret)', '✈️', '#3B82F6', 'tCO₂e')
ON CONFLICT DO NOTHING;

-- Scopes pour Aviation
WITH s AS (SELECT id FROM sectors WHERE name='Aviation' LIMIT 1)
INSERT INTO scope_definitions (sector_id, scope_number, label, title, description, formula, unit, variables_json)
SELECT s.id, 1, 'Scope 1', 'Combustion kérosène (directe)',
  'Émissions directes liées à la combustion du carburant lors des vols',
  'nb_appareils * heures_vol * consommation_horaire * facteur_emission_kerosene / 1000',
  'tCO₂e',
  '[{"key":"heures_vol","description":"Heures de vol annuelles par appareil"},{"key":"consommation_horaire","description":"Consommation kérosène en kg/h"},{"key":"facteur_emission_kerosene","description":"Facteur d emission kérosène (kg CO₂e/kg) — défaut : 2.54"}]'
FROM s
ON CONFLICT DO NOTHING;

WITH s AS (SELECT id FROM sectors WHERE name='Aviation' LIMIT 1)
INSERT INTO scope_definitions (sector_id, scope_number, label, title, description, formula, unit, variables_json)
SELECT s.id, 2, 'Scope 2', 'Énergie au sol',
  'Consommation électrique des installations aéroportuaires',
  'nb_appareils * energie_sol_kwh * facteur_electricite / 1000',
  'tCO₂e',
  '[{"key":"energie_sol_kwh","description":"Consommation électrique annuelle en kWh par appareil"},{"key":"facteur_electricite","description":"Facteur d emission électricité (kg CO₂e/kWh) — défaut : 0.057"}]'
FROM s
ON CONFLICT DO NOTHING;

WITH s AS (SELECT id FROM sectors WHERE name='Aviation' LIMIT 1)
INSERT INTO scope_definitions (sector_id, scope_number, label, title, description, formula, unit, variables_json)
SELECT s.id, 3, 'Scope 3', 'Chaîne de valeur',
  'Fabrication, maintenance, fret, passagers',
  'nb_appareils * (masse_fret_tonnes * 0.8 + nb_passagers * 0.1)',
  'tCO₂e',
  '[{"key":"masse_fret_tonnes","description":"Masse de fret transportée en tonnes/an"},{"key":"nb_passagers","description":"Nombre de passagers transportés par an"}]'
FROM s
ON CONFLICT DO NOTHING;

-- Équipement exemple
WITH s AS (SELECT id FROM sectors WHERE name='Aviation' LIMIT 1)
INSERT INTO equipment_presets (sector_id, name, manufacturer, family, category, preset_values_json)
SELECT s.id, 'Airbus A320', 'Airbus', 'Court-moyen courrier', 'Avion commercial',
  '{"heures_vol":3500,"consommation_horaire":2200,"facteur_emission_kerosene":2.54,"energie_sol_kwh":15000,"facteur_electricite":0.057,"masse_fret_tonnes":5,"nb_passagers":18000}'
FROM s
ON CONFLICT DO NOTHING;

-- ── SAMPLE DATA : Secteur Industrie ──────────────────────────
INSERT INTO sectors (name, description, icon, color, unit_label) VALUES
('Industrie', 'Émissions industrielles : usines, production, énergie', '🏭', '#EF4444', 'tCO₂e')
ON CONFLICT DO NOTHING;

WITH s AS (SELECT id FROM sectors WHERE name='Industrie' LIMIT 1)
INSERT INTO scope_definitions (sector_id, scope_number, label, title, description, formula, unit, variables_json)
SELECT s.id, 1, 'Scope 1', 'Combustion directe',
  'Combustion de gaz naturel et fioul dans les procédés industriels',
  'nb_appareils * consommation_gaz_mwh * 0.202 + consommation_fioul_litres * 0.00268',
  'tCO₂e',
  '[{"key":"consommation_gaz_mwh","description":"Consommation gaz naturel en MWh/an"},{"key":"consommation_fioul_litres","description":"Consommation fioul en litres/an"}]'
FROM s
ON CONFLICT DO NOTHING;

WITH s AS (SELECT id FROM sectors WHERE name='Industrie' LIMIT 1)
INSERT INTO scope_definitions (sector_id, scope_number, label, title, description, formula, unit, variables_json)
SELECT s.id, 2, 'Scope 2', 'Énergie achetée',
  'Consommation électrique des machines et équipements',
  'nb_appareils * consommation_electrique_kwh * 0.000057',
  'tCO₂e',
  '[{"key":"consommation_electrique_kwh","description":"Consommation électrique annuelle en kWh"}]'
FROM s
ON CONFLICT DO NOTHING;

-- ── SAMPLE DATA : Secteur Transport Routier ───────────────────
INSERT INTO sectors (name, description, icon, color, unit_label) VALUES
('Transport Routier', 'Émissions des véhicules utilitaires et poids lourds', '🚚', '#F59E0B', 'tCO₂e')
ON CONFLICT DO NOTHING;

WITH s AS (SELECT id FROM sectors WHERE name='Transport Routier' LIMIT 1)
INSERT INTO scope_definitions (sector_id, scope_number, label, title, description, formula, unit, variables_json)
SELECT s.id, 1, 'Scope 1', 'Carburant consommé',
  'Émissions directes des véhicules (diesel, essence)',
  'nb_appareils * km_parcourus * consommation_100km / 100 * facteur_emission_diesel / 1000',
  'tCO₂e',
  '[{"key":"km_parcourus","description":"Kilomètres parcourus par véhicule et par an"},{"key":"consommation_100km","description":"Consommation en L/100km"},{"key":"facteur_emission_diesel","description":"Facteur d emission diesel (kg CO₂e/L) — défaut : 2.65"}]'
FROM s
ON CONFLICT DO NOTHING;

WITH s AS (SELECT id FROM sectors WHERE name='Transport Routier' LIMIT 1)
INSERT INTO equipment_presets (sector_id, name, manufacturer, family, category, preset_values_json)
SELECT s.id, 'Mercedes Actros 2600', 'Mercedes-Benz', 'Poids lourd', 'Camion longue distance',
  '{"km_parcourus":120000,"consommation_100km":28,"facteur_emission_diesel":2.65}'
FROM s
ON CONFLICT DO NOTHING;

-- ── DROITS (si l'user pfe n'est pas propriétaire des tables) ─
-- À exécuter une seule fois en tant que superuser postgres si besoin :
-- GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO pfe;
-- GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO pfe;
-- REASSIGN OWNED BY postgres TO pfe;
