package it.fina.officina.web;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import it.fina.officina.service.NuovoIngresso;
import it.fina.officina.service.OfficinaService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;

@Path("/nuovo")
@Produces(MediaType.TEXT_HTML)
public class NuovoPage {

    @Inject
    Template nuovo;

    @Inject
    OfficinaService officinaService;

    @GET
    public TemplateInstance mostra() {
        return nuovo.data("dati", new NuovoIngresso()).data("errore", "");
    }

    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response registra(
            @FormParam("targa") String targa,
            @FormParam("marca") String marca,
            @FormParam("modello") String modello,
            @FormParam("nome") String nome,
            @FormParam("cognome") String cognome,
            @FormParam("telefono") String telefono,
            @FormParam("email") String email,
            @FormParam("note") String note) {
        NuovoIngresso dati = new NuovoIngresso();
        dati.targa = targa;
        dati.marca = marca;
        dati.modello = modello;
        dati.nome = nome;
        dati.cognome = cognome;
        dati.telefono = telefono;
        dati.email = email;
        dati.note = note;

        String errore = officinaService.controllaIngresso(dati);
        if (!errore.isEmpty()) {
            String pagina = nuovo.data("dati", dati).data("errore", errore).render();
            return Response.status(400).entity(pagina).build();
        }

        officinaService.registraIngresso(dati);
        return Response.seeOther(URI.create("/")).build();
    }
}
