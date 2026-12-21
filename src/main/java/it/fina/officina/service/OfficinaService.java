package it.fina.officina.service;

import it.fina.officina.entity.Ingresso;
import it.fina.officina.entity.Proprietario;
import it.fina.officina.entity.StatoLavorazione;
import it.fina.officina.entity.Veicolo;
import it.fina.officina.repository.IngressoRepository;
import it.fina.officina.repository.ProprietarioRepository;
import it.fina.officina.repository.VeicoloRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

// I metodi "controlla..." restituiscono un messaggio di errore, oppure "" se va tutto bene.
@ApplicationScoped
public class OfficinaService {

    @Inject
    IngressoRepository ingressoRepository;

    @Inject
    VeicoloRepository veicoloRepository;

    @Inject
    ProprietarioRepository proprietarioRepository;

    public List<Ingresso> cercaPresenti(String data) {
        if (data == null || data.isBlank()) {
            return ingressoRepository.trovaPresenti();
        }
        LocalDate giorno = LocalDate.parse(data, DateTimeFormatter.ofPattern("uuuu-MM-dd"));
        return ingressoRepository.trovaPresentiNelGiorno(
                giorno.atStartOfDay(), giorno.plusDays(1).atStartOfDay());
    }

    public List<Ingresso> cercaRitirati() {
        return ingressoRepository.trovaRitirati();
    }

    public List<Ingresso> cercaStorico(String targa) {
        return ingressoRepository.trovaPerTarga(pulisciTarga(targa));
    }

    public Ingresso trovaIngresso(Long id) {
        return ingressoRepository.findById(id);
    }

    @Transactional
    public Ingresso registraIngresso(NuovoIngresso dati) {
        String targa = pulisciTarga(dati.targa);

        Veicolo veicolo = veicoloRepository.trovaPerTarga(targa);
        if (veicolo == null) {
            veicolo = new Veicolo();
            veicolo.setTarga(targa);
        }
        veicolo.setMarca(dati.marca.trim());
        veicolo.setModello(dati.modello.trim());
        veicoloRepository.persist(veicolo);

        String nome = dati.nome.trim();
        String cognome = dati.cognome.trim();
        String telefono = dati.telefono.trim();
        Proprietario proprietario = proprietarioRepository.trovaUguale(nome, cognome, telefono);
        if (proprietario == null) {
            proprietario = new Proprietario();
            proprietario.setNome(nome);
            proprietario.setCognome(cognome);
            proprietario.setTelefono(telefono);
        }
        if (!eVuoto(dati.email)) {
            proprietario.setEmail(dati.email.trim());
        }
        proprietarioRepository.persist(proprietario);

        Ingresso ingresso = new Ingresso();
        ingresso.setVeicolo(veicolo);
        ingresso.setProprietario(proprietario);
        ingresso.setStato(StatoLavorazione.ARRIVATO);
        ingresso.setDataIngresso(LocalDateTime.now());
        ingresso.setNote(dati.note);
        ingressoRepository.persist(ingresso);
        return ingresso;
    }

    @Transactional
    public Ingresso cambiaStato(Long id) {
        Ingresso ingresso = trovaIngresso(id);
        StatoLavorazione successivo = ingresso.getStato().getSuccessivo();
        ingresso.setStato(successivo);

        LocalDateTime adesso = LocalDateTime.now();
        if (successivo == StatoLavorazione.IN_LAVORAZIONE) {
            ingresso.setDataInizioLavorazione(adesso);
        }
        if (successivo == StatoLavorazione.PRONTO) {
            ingresso.setDataFineLavorazione(adesso);
        }
        if (successivo == StatoLavorazione.RITIRATO) {
            ingresso.setDataRitiro(adesso);
        }
        return ingresso;
    }

    @Transactional
    public Ingresso salvaNote(Long id, String note) {
        Ingresso ingresso = trovaIngresso(id);
        ingresso.setNote(note);
        return ingresso;
    }

    public String controllaData(String data) {
        if (eVuoto(data)) {
            return "";
        }
        if (!data.matches("20[0-9]{2}-(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])")) {
            return "Data non valida: usa il formato AAAA-MM-GG";
        }
        return "";
    }

    public String controllaIngresso(NuovoIngresso dati) {
        if (dati == null) {
            return "Mancano i dati dell'ingresso";
        }
        if (eVuoto(dati.targa) || eVuoto(dati.marca) || eVuoto(dati.modello)
                || eVuoto(dati.nome) || eVuoto(dati.cognome) || eVuoto(dati.telefono)) {
            return "Compila tutti i campi obbligatori";
        }
        // Due lettere, tre numeri, due lettere
        String targa = pulisciTarga(dati.targa);
        if (!targa.matches("[A-Z]{2}[0-9]{3}[A-Z]{2}")) {
            return "La targa deve essere nel formato AB123CD";
        }
        if (dati.marca.length() > 50 || dati.modello.length() > 50) {
            return "Marca e modello possono avere al massimo 50 caratteri";
        }
        if (dati.nome.length() > 100 || dati.cognome.length() > 100) {
            return "Nome e cognome possono avere al massimo 100 caratteri";
        }
        if (!dati.telefono.matches("[0-9+ ]{6,20}")) {
            return "Il telefono deve avere da 6 a 20 caratteri: solo numeri, spazi e +";
        }
        if (!eVuoto(dati.email) && (!dati.email.contains("@") || dati.email.length() > 255)) {
            return "L'email non è valida";
        }
        if (ingressoRepository.eGiaPresente(targa)) {
            return "Il veicolo " + targa + " è già in officina";
        }
        return controllaNote(dati.note);
    }

    public String controllaStato(Ingresso ingresso, String nuovoStato) {
        StatoLavorazione successivo = ingresso.getStato().getSuccessivo();
        if (successivo == null) {
            return "Il veicolo è già stato ritirato";
        }
        if (!successivo.name().equals(nuovoStato)) {
            return "Dopo \"" + ingresso.getStato().getEtichetta()
                    + "\" si può passare solo a \"" + successivo.getEtichetta() + "\"";
        }
        return "";
    }

    public String controllaNote(String note) {
        if (note != null && note.length() > 1000) {
            return "Le note possono avere al massimo 1000 caratteri";
        }
        return "";
    }

    private boolean eVuoto(String testo) {
        return testo == null || testo.isBlank();
    }

    // "ab 123-cd" diventa "AB123CD"
    private String pulisciTarga(String targa) {
        if (targa == null) {
            return "";
        }
        return targa.replace(" ", "").replace("-", "").toUpperCase();
    }
}
