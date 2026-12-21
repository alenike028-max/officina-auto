package it.fina.officina.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import it.fina.officina.entity.Ingresso;
import it.fina.officina.entity.StatoLavorazione;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class IngressoRepository implements PanacheRepository<Ingresso> {

    public List<Ingresso> trovaPresenti() {
        return list("stato <> ?1 order by dataIngresso", StatoLavorazione.RITIRATO);
    }

    // I veicoli presenti in un giorno: entrati prima che finisse e non ancora ritirati quando e' iniziato
    public List<Ingresso> trovaPresentiNelGiorno(LocalDateTime inizioGiorno, LocalDateTime fineGiorno) {
        return list("dataIngresso < ?1 and (dataRitiro is null or dataRitiro >= ?2) order by dataIngresso",
                fineGiorno, inizioGiorno);
    }

    // I veicoli gia' ritirati, dal piu' recente
    public List<Ingresso> trovaRitirati() {
        return list("stato = ?1 order by dataRitiro desc", StatoLavorazione.RITIRATO);
    }

    public List<Ingresso> trovaPerTarga(String targa) {
        return list("veicolo.targa = ?1 order by dataIngresso desc", targa);
    }

    public boolean eGiaPresente(String targa) {
        return count("veicolo.targa = ?1 and stato <> ?2", targa, StatoLavorazione.RITIRATO) > 0;
    }
}
