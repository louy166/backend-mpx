-- ===================================================================
-- Initialisation des extensions PostgreSQL / PostGIS et des schémas
-- Exigences : EX-019, EX-360, EX-425
-- ===================================================================
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "postgis";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- Schémas strictement cloisonnés (aucune clé étrangère vers public)
CREATE SCHEMA IF NOT EXISTS vip;
CREATE SCHEMA IF NOT EXISTS capital;
