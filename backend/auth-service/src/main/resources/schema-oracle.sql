-- ============================================================
-- PANTRY NOIR — Auth Service (Oracle 11g XE)
-- Run as user: pantry_auth
-- ============================================================

CREATE SEQUENCE AUTH_USERS_SEQ
    START WITH 1
    INCREMENT BY 1
    NOCACHE
    NOCYCLE;

CREATE TABLE AUTH_USERS (
    ID         NUMBER(19)         NOT NULL,
    NAME       VARCHAR2(120)      NOT NULL,
    EMAIL      VARCHAR2(180)      NOT NULL,
    PASSWORD   VARCHAR2(255)      NOT NULL,
    ROLE       VARCHAR2(30)       DEFAULT 'USER' NOT NULL,
    CREATED_AT TIMESTAMP          NOT NULL,
    UPDATED_AT TIMESTAMP          NOT NULL,
    CONSTRAINT PK_AUTH_USERS PRIMARY KEY (ID),
    CONSTRAINT UK_AUTH_USERS_EMAIL UNIQUE (EMAIL)
);
