package it.fina.officina.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import it.fina.officina.entity.Veicolo;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class VeicoloRepository implements PanacheRepository<Veicolo> {

    public Veicolo trovaPerTarga(String targa) {
        return find("targa", targa).firstResult();
    }
}
