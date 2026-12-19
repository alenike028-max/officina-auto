package it.fina.officina.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import it.fina.officina.entity.Proprietario;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProprietarioRepository implements PanacheRepository<Proprietario> {

    public Proprietario trovaUguale(String nome, String cognome, String telefono) {
        return find("lower(nome) = lower(?1) and lower(cognome) = lower(?2) and telefono = ?3",
                nome, cognome, telefono).firstResult();
    }
}
