package it.fina.officina.web;

import it.fina.officina.entity.Ingresso;
import it.fina.officina.service.ExcelService;
import it.fina.officina.service.NuovoIngresso;
import it.fina.officina.service.OfficinaService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Path("/api/ingressi")
@Produces(MediaType.APPLICATION_JSON)
public class IngressoResource {

    @Inject
    OfficinaService officinaService;

    @Inject
    ExcelService excelService;

    @GET
    public Response presenti(@QueryParam("data") String data) {
        String errore = officinaService.controllaData(data);
        if (!errore.isEmpty()) {
            return rispondiErrore(400, errore);
        }
        return Response.ok(officinaService.cercaPresenti(data)).build();
    }

    @GET
    @Path("/{id}")
    public Response dettaglio(@PathParam("id") Long id) {
        Ingresso ingresso = officinaService.trovaIngresso(id);
        if (ingresso == null) {
            return rispondiErrore(404, "Ingresso non trovato");
        }
        return Response.ok(ingresso).build();
    }

    @GET
    @Path("/storico/{targa}")
    public List<Ingresso> storico(@PathParam("targa") String targa) {
        return officinaService.cercaStorico(targa);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response registra(NuovoIngresso dati) {
        String errore = officinaService.controllaIngresso(dati);
        if (!errore.isEmpty()) {
            return rispondiErrore(400, errore);
        }
        Ingresso ingresso = officinaService.registraIngresso(dati);
        return Response.status(201).entity(ingresso).build();
    }

    @PATCH
    @Path("/{id}/stato")
    public Response cambiaStato(@PathParam("id") Long id, @QueryParam("nuovo") String nuovo) {
        Ingresso ingresso = officinaService.trovaIngresso(id);
        if (ingresso == null) {
            return rispondiErrore(404, "Ingresso non trovato");
        }
        String errore = officinaService.controllaStato(ingresso, nuovo);
        if (!errore.isEmpty()) {
            return rispondiErrore(400, errore);
        }
        return Response.ok(officinaService.cambiaStato(id)).build();
    }

    @PUT
    @Path("/{id}/note")
    @Consumes(MediaType.TEXT_PLAIN)
    public Response salvaNote(@PathParam("id") Long id, String note) {
        if (officinaService.trovaIngresso(id) == null) {
            return rispondiErrore(404, "Ingresso non trovato");
        }
        String errore = officinaService.controllaNote(note);
        if (!errore.isEmpty()) {
            return rispondiErrore(400, errore);
        }
        return Response.ok(officinaService.salvaNote(id, note)).build();
    }

    @GET
    @Path("/excel")
    @Produces("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public Response excel(@QueryParam("data") String data) throws IOException {
        String errore = officinaService.controllaData(data);
        if (!errore.isEmpty()) {
            return rispondiErrore(400, errore);
        }
        byte[] file = excelService.creaExcel(officinaService.cercaPresenti(data));
        return Response.ok(file)
                .header("Content-Disposition", "attachment; filename=veicoli.xlsx")
                .build();
    }

    private Response rispondiErrore(int codice, String messaggio) {
        return Response.status(codice)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("errore", messaggio))
                .build();
    }
}
