# Officina

Applicazione web per gestire i veicoli di un'officina: ingressi, stato della lavorazione, storico ed esportazione in Excel.

## Cosa fa

- Mostra i veicoli presenti adesso o in un giorno scelto
- Registra l'ingresso di un veicolo
- Cambia lo stato: Arrivato, Accettato, In lavorazione, Pronto, Ritirato
- Salva le note sui lavori
- Cerca tutte le visite di un veicolo dalla targa
- Scarica l'elenco dei veicoli presenti in un file Excel

## Tecnologie

Java 21, Quarkus, PostgreSQL, Qute (pagine HTML), Apache POI (Excel), Maven.

## Come avviarlo

1. Creare il database in PostgreSQL:

   ```sql
   CREATE DATABASE officina;
   ```

2. Collegarsi a quel database ed eseguire `database/schema.sql`, poi `database/dati-esempio.sql` per avere dei dati di prova. Attenzione: `schema.sql` cancella le tabelle, se esistono già.

3. Creare nella cartella del progetto un file `.env` con la password dell'utente `postgres`:

   ```
   DB_PASSWORD=la-tua-password
   ```

4. Avviare il progetto con Maven e aprire <http://localhost:8080>:

   ```
   mvn quarkus:dev
   ```

   In IntelliJ: pannello Maven, poi Plugins, quarkus, `quarkus:dev`.

## Come è organizzato

| Cartella | Contenuto |
|---|---|
| `database` | Script che creano le tabelle e i dati di prova |
| `entity` | Le classi che rappresentano le tabelle |
| `repository` | Le ricerche nel database |
| `service` | Le regole dell'officina e il file Excel |
| `web` | Le API REST e le pagine |
| `templates` | Le pagine HTML |

Una richiesta fa sempre lo stesso percorso: `web` → `service` → `repository` → database.

## Database

- **proprietario**: chi porta il veicolo
- **veicolo**: targa, marca e modello
- **ingresso**: una visita in officina, collegata a un veicolo e a un proprietario

Il proprietario è collegato all'ingresso e non al veicolo: se l'auto viene venduta, le visite vecchie mostrano ancora il proprietario di allora.

## API REST

| Metodo | Indirizzo | Cosa fa |
|---|---|---|
| GET | `/api/ingressi` | Veicoli presenti adesso |
| GET | `/api/ingressi?data=2026-12-19` | Veicoli presenti in un giorno |
| GET | `/api/ingressi/1` | Un singolo ingresso |
| GET | `/api/ingressi/storico/AB123CD` | Tutte le visite di una targa |
| POST | `/api/ingressi` | Registra un ingresso |
| PATCH | `/api/ingressi/1/stato?nuovo=ACCETTATO` | Passa allo stato successivo |
| PUT | `/api/ingressi/1/note` | Salva le note (testo semplice) |
| GET | `/api/ingressi/excel` | Scarica il file Excel (accetta anche `?data=`) |

Esempio di dati per registrare un ingresso:

```json
{
  "targa": "ZZ999ZZ",
  "marca": "Ford",
  "modello": "Fiesta",
  "nome": "Anna",
  "cognome": "Neri",
  "telefono": "3201112233",
  "email": "anna.neri@email.it",
  "note": "Controllo freni"
}
```

Codici di risposta: `200` tutto bene, `201` creato, `400` dati sbagliati, `404` non trovato.

## Regole

- La targa ha il formato `AB123CD`. Spazi, trattini e minuscole vengono sistemati da soli.
- Un veicolo già in officina non può essere registrato di nuovo finché non viene ritirato.
- Lo stato va avanti di un passo alla volta. Le date si aggiornano da sole.
