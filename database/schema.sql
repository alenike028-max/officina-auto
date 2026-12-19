-- ATTENZIONE: cancella le tabelle se esistono gia'

DROP TABLE IF EXISTS ingresso;
DROP TABLE IF EXISTS veicolo;
DROP TABLE IF EXISTS proprietario;

CREATE TABLE proprietario (
    id        BIGSERIAL    PRIMARY KEY,
    nome      VARCHAR(100) NOT NULL,
    cognome   VARCHAR(100) NOT NULL,
    telefono  VARCHAR(20)  NOT NULL,
    email     VARCHAR(255)
);

CREATE TABLE veicolo (
    id       BIGSERIAL   PRIMARY KEY,
    targa    VARCHAR(7)  NOT NULL UNIQUE,
    marca    VARCHAR(50) NOT NULL,
    modello  VARCHAR(50) NOT NULL
);

CREATE TABLE ingresso (
    id                       BIGSERIAL     PRIMARY KEY,
    veicolo_id               BIGINT        NOT NULL REFERENCES veicolo (id),
    proprietario_id          BIGINT        NOT NULL REFERENCES proprietario (id),
    stato                    VARCHAR(20)   NOT NULL
        CHECK (stato IN ('ARRIVATO', 'ACCETTATO', 'IN_LAVORAZIONE', 'PRONTO', 'RITIRATO')),
    data_ingresso            TIMESTAMP     NOT NULL,
    data_inizio_lavorazione  TIMESTAMP,
    data_fine_lavorazione    TIMESTAMP,
    data_ritiro              TIMESTAMP,
    note                     VARCHAR(1000)
);

CREATE UNIQUE INDEX un_solo_ingresso_aperto
    ON ingresso (veicolo_id) WHERE stato <> 'RITIRATO';
