package it.fina.officina.web;

import io.quarkus.qute.Template;
import it.fina.officina.entity.Ingresso;
import it.fina.officina.service.OfficinaService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;

@Path("/dettaglio/{id}")
@Produces(MediaType.TEXT_HTML)
public class DettaglioPage {

    @Inject
    Template dettaglio;

    @Inject
    OfficinaService officinaService;

    @GET
    public Response mostra(@PathParam("id") Long id) {
        Ingresso ingresso = officinaService.trovaIngresso(id);
        if (ingresso == null) {
            return tornaAllaHome();
        }
        return mostraPagina(200, ingresso, "");
    }

    @POST
    @Path("/stato")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response cambiaStato(@PathParam("id") Long id, @FormParam("nuovo") String nuovo) {
        Ingresso ingresso = officinaService.trovaIngresso(id);
        if (ingresso == null) {
            return tornaAllaHome();
        }
        String errore = officinaService.controllaStato(ingresso, nuovo);
        if (!errore.isEmpty()) {
            return mostraPagina(400, ingresso, errore);
        }
        officinaService.cambiaStato(id);
        return Response.seeOther(URI.create("/dettaglio/" + id)).build();
    }

    @POST
    @Path("/note")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response salvaNote(@PathParam("id") Long id, @FormParam("note") String note) {
        Ingresso ingresso = officinaService.trovaIngresso(id);
        if (ingresso == null) {
            return tornaAllaHome();
        }
        String errore = officinaService.controllaNote(note);
        if (!errore.isEmpty()) {
            return mostraPagina(400, ingresso, errore);
        }
        officinaService.salvaNote(id, note);
        return Response.seeOther(URI.create("/dettaglio/" + id)).build();
    }

    private Response mostraPagina(int codice, Ingresso ingresso, String errore) {
        String pagina = dettaglio.data("i", ingresso).data("errore", errore).render();
        return Response.status(codice).entity(pagina).build();
    }

    private Response tornaAllaHome() {
        return Response.seeOther(URI.create("/")).build();
    }
}
