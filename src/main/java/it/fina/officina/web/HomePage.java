package it.fina.officina.web;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import it.fina.officina.entity.Ingresso;
import it.fina.officina.service.OfficinaService;
import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/")
public class HomePage {

    @Inject
    Template home;

    @Inject
    OfficinaService officinaService;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance mostra(@QueryParam("data") @DefaultValue("") String data) {
        List<Ingresso> ingressi = List.of();
        String errore = officinaService.controllaData(data);
        if (errore.isEmpty()) {
            ingressi = officinaService.cercaPresenti(data);
        }
        return home.data("ingressi", ingressi)
                .data("data", data)
                .data("errore", errore);
    }
}
