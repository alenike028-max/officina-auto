INSERT INTO proprietario (nome, cognome, telefono, email) VALUES
    ('Mario', 'Rossi', '3331234567', 'mario.rossi@email.it'),
    ('Laura', 'Bianchi', '3479876543', NULL),
    ('Giuseppe', 'Verdi', '3405551234', 'g.verdi@email.it');

INSERT INTO veicolo (targa, marca, modello) VALUES
    ('AB123CD', 'Fiat', 'Panda'),
    ('EF456GH', 'Volkswagen', 'Golf'),
    ('LM789NP', 'Toyota', 'Yaris');

INSERT INTO ingresso (veicolo_id, proprietario_id, stato, data_ingresso,
                      data_inizio_lavorazione, data_fine_lavorazione, data_ritiro, note) VALUES
    (1, 1, 'RITIRATO', '2026-11-03 08:30',
     '2026-11-03 10:00', '2026-11-04 17:00', '2026-11-05 09:15', 'Tagliando e cambio olio');

INSERT INTO ingresso (veicolo_id, proprietario_id, stato, data_ingresso,
                      data_inizio_lavorazione, note) VALUES
    (1, 2, 'IN_LAVORAZIONE', NOW() - INTERVAL '1 day',
     NOW() - INTERVAL '3 hours', 'Rumore dalla ruota anteriore destra');

INSERT INTO ingresso (veicolo_id, proprietario_id, stato, data_ingresso) VALUES
    (2, 2, 'ARRIVATO', NOW());

INSERT INTO ingresso (veicolo_id, proprietario_id, stato, data_ingresso,
                      data_inizio_lavorazione, data_fine_lavorazione, note) VALUES
    (3, 3, 'PRONTO', NOW() - INTERVAL '3 days',
     NOW() - INTERVAL '2 days', NOW() - INTERVAL '1 day', 'Sostituite pastiglie dei freni');
