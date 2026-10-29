-- ===================================================================
-- Initialisation des extensions PostgreSQL / PostGIS et des schémas
-- Exigences : EX-019, EX-036, EX-360, EX-425
-- ===================================================================
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "postgis";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- Schémas strictement cloisonnés (aucune clé étrangère vers public)
CREATE SCHEMA IF NOT EXISTS vip;
CREATE SCHEMA IF NOT EXISTS capital;

-- Séquence atomique pour la référence métier des biens (FM-AAAA-NNNNN, EX-036)
CREATE SEQUENCE IF NOT EXISTS public.seq_bien_reference START WITH 1 INCREMENT BY 1;
