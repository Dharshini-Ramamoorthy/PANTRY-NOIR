-- ============================================================
-- PANTRY NOIR — Oracle 11g XE Schema Isolation Script
-- Run as SYSTEM (or DBA user) in Oracle 11g XE.
-- Each microservice owns an isolated database user/schema.
-- ============================================================

-- 1. Auth Service schema
CREATE USER pantry_auth IDENTIFIED BY pantry_auth
    DEFAULT TABLESPACE users
    TEMPORARY TABLESPACE temp
    QUOTA UNLIMITED ON users;
GRANT CONNECT, RESOURCE, CREATE SESSION, CREATE TABLE, CREATE SEQUENCE TO pantry_auth;

-- 2. Pantry Service schema
CREATE USER pantry_items IDENTIFIED BY pantry_items
    DEFAULT TABLESPACE users
    TEMPORARY TABLESPACE temp
    QUOTA UNLIMITED ON users;
GRANT CONNECT, RESOURCE, CREATE SESSION, CREATE TABLE, CREATE SEQUENCE TO pantry_items;

-- 3. Cooking Service schema
CREATE USER pantry_cooking IDENTIFIED BY pantry_cooking
    DEFAULT TABLESPACE users
    TEMPORARY TABLESPACE temp
    QUOTA UNLIMITED ON users;
GRANT CONNECT, RESOURCE, CREATE SESSION, CREATE TABLE, CREATE SEQUENCE TO pantry_cooking;

-- 4. Impact Service schema
CREATE USER pantry_impact IDENTIFIED BY pantry_impact
    DEFAULT TABLESPACE users
    TEMPORARY TABLESPACE temp
    QUOTA UNLIMITED ON users;
GRANT CONNECT, RESOURCE, CREATE SESSION, CREATE TABLE, CREATE SEQUENCE TO pantry_impact;
